const Complaint          = require('../models/Complaint');
const { Notification }   = require('../models/other');
const { sendPushNotification } = require('../utils/fcm');
const User               = require('../models/User');

// ── GET /api/v1/complaints ─────────────────────────────────────────────────────
exports.getComplaints = async (req, res) => {
  const { status, category, priority, page = 1, limit = 20 } = req.query;
  const skip = (page - 1) * limit;

  const filter = {};
  if (req.user.role === 'student') filter.student    = req.user._id;
  if (req.user.role === 'faculty') filter.assignedTo = req.user._id;
  if (status)   filter.status   = status;
  if (category) filter.category = category;
  if (priority) filter.priority = priority;

  const [items, total] = await Promise.all([
    Complaint.find(filter)
      .populate('student',    'name rollNo email')
      .populate('assignedTo', 'name employeeId designation department')
      .sort({ createdAt: -1 })
      .skip(skip)
      .limit(parseInt(limit)),
    Complaint.countDocuments(filter)
  ]);

  res.json({
    success: true,
    data: { items, total, page: parseInt(page), totalPages: Math.ceil(total / limit) }
  });
};

// ── GET /api/v1/complaints/:id ────────────────────────────────────────────────
exports.getComplaintById = async (req, res) => {
  const complaint = await Complaint.findById(req.params.id)
    .populate('student',    'name rollNo email phone branch semester')
    .populate('assignedTo', 'name employeeId designation department email phone');

  if (!complaint) return res.status(404).json({ success: false, message: 'Complaint not found' });

  if (req.user.role === 'student' && complaint.student._id.toString() !== req.user._id.toString()) {
    return res.status(403).json({ success: false, message: 'Access denied' });
  }

  res.json({ success: true, data: complaint });
};

// ── POST /api/v1/complaints ───────────────────────────────────────────────────
exports.createComplaint = async (req, res) => {
  const { title, description, category, subCategory, priority, relatedSubjectId } = req.body;

  const complaint = await Complaint.create({
    title, description, category, subCategory, priority,
    student:        req.user._id,
    relatedSubject: relatedSubjectId || null,
  });

  await complaint.populate('student', 'name rollNo');

  const admins = await User.find({ role: 'admin', isActive: true });
  for (const admin of admins) {
    await createNotification(admin._id, {
      title: '📝 New Complaint Submitted',
      body:  `${complaint.student.name} submitted: "${title}"`,
      type:  'status_update',
      complaintId: complaint._id,
    });
    sendPushNotification(admin.fcmTokens, {
      title: '📝 New Complaint',
      body:  `${complaint.student.name}: "${title}"`,
      data:  { type: 'status_update', complaintId: complaint._id.toString(), screen: 'complaint_detail' }
    });
  }

  res.status(201).json({ success: true, data: complaint });
};

// ── PUT /api/v1/complaints/:id/status ────────────────────────────────────────
exports.updateStatus = async (req, res) => {
  const { status, resolutionNotes, internalRemarks } = req.body;
  const complaint = await Complaint.findById(req.params.id).populate('student', 'name fcmTokens');

  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });

  if (req.user.role === 'faculty' && complaint.assignedTo?.toString() !== req.user._id.toString()) {
    return res.status(403).json({ success: false, message: 'Not your complaint' });
  }

  complaint.status = status;
  if (resolutionNotes) complaint.resolutionNotes = resolutionNotes;
  if (internalRemarks) complaint.internalRemarks = internalRemarks;

  complaint.timeline = complaint.timeline.map(node => ({ ...node.toObject(), isCurrent: false }));
  complaint.timeline.push({
    title:       statusToTitle(status),
    description: resolutionNotes || `Status changed to ${status}`,
    date:        new Date(),
    isCompleted: true,
    isCurrent:   status !== 'resolved',
    performedBy: req.user._id,
  });

  await complaint.save();
  await complaint.populate('student assignedTo');

  if (complaint.student) {
    const msg = status === 'resolved'
      ? `✅ Resolved: "${complaint.title}"`
      : `🔄 Status updated to ${status}: "${complaint.title}"`;

    await createNotification(complaint.student._id, {
      title: 'Complaint Status Updated',
      body:  msg,
      type:  'status_update',
      complaintId: complaint._id,
    });
    sendPushNotification(complaint.student.fcmTokens, {
      title: 'Complaint Status Updated',
      body:  msg,
      data:  { type: 'status_update', complaintId: complaint._id.toString(), screen: 'complaint_detail' }
    });
  }

  res.json({ success: true, data: complaint });
};

// ── PUT /api/v1/complaints/:id/assign ────────────────────────────────────────
exports.assignComplaint = async (req, res) => {
  const { facultyId, adminNote } = req.body;
  const [complaint, faculty] = await Promise.all([
    Complaint.findById(req.params.id).populate('student', 'name fcmTokens'),
    User.findById(facultyId)
  ]);

  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });
  if (!faculty || faculty.role !== 'faculty') {
    return res.status(400).json({ success: false, message: 'Invalid faculty ID' });
  }

  complaint.assignedTo = faculty._id;
  complaint.status = 'in_progress';
  if (adminNote) complaint.adminRemarks = adminNote;

  complaint.timeline.forEach(n => { n.isCurrent = false; });
  complaint.timeline.push({
    title:       'Assigned to Faculty',
    description: `Assigned to ${faculty.name}`,
    date:        new Date(),
    isCompleted: true,
    isCurrent:   true,
    performedBy: req.user._id,
  });

  await complaint.save();
  await complaint.populate('student assignedTo');

  await createNotification(faculty._id, {
    title: '📋 New Complaint Assigned',
    body:  `You have been assigned: "${complaint.title}"`,
    type:  'status_update',
    complaintId: complaint._id,
  });
  sendPushNotification(faculty.fcmTokens, {
    title: 'Complaint Assigned to You',
    body:  complaint.title,
    data:  { type: 'status_update', complaintId: complaint._id.toString() }
  });

  if (complaint.student) {
    await createNotification(complaint.student._id, {
      title: 'Complaint Assigned',
      body:  `Your complaint has been assigned to ${faculty.name}`,
      type:  'status_update',
      complaintId: complaint._id,
    });
    sendPushNotification(complaint.student.fcmTokens, {
      title: 'Complaint Assigned',
      body:  `Assigned to ${faculty.name}`,
      data:  { type: 'status_update', complaintId: complaint._id.toString() }
    });
  }

  res.json({ success: true, data: complaint });
};

// ── PUT /api/v1/complaints/:id/admin-remarks ──────────────────────────────────
exports.addAdminRemarks = async (req, res) => {
  const complaint = await Complaint.findByIdAndUpdate(
    req.params.id,
    { adminRemarks: req.body.adminRemarks },
    { new: true }
  ).populate('student assignedTo');

  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });
  res.json({ success: true, data: complaint });
};

// ── PUT /api/v1/complaints/:id/escalate ───────────────────────────────────────
exports.escalateComplaint = async (req, res) => {
  const complaint = await Complaint.findByIdAndUpdate(
    req.params.id,
    { isEscalated: true, priority: 'high' },
    { new: true }
  ).populate('student assignedTo');

  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });
  res.json({ success: true, data: complaint });
};

// ── DELETE /api/v1/complaints/:id ─────────────────────────────────────────────
exports.deleteComplaint = async (req, res) => {
  const complaint = await Complaint.findById(req.params.id);
  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });

  if (req.user.role === 'student' && complaint.student.toString() !== req.user._id.toString()) {
    return res.status(403).json({ success: false, message: 'Access denied' });
  }

  await complaint.deleteOne();
  res.json({ success: true, data: { message: 'Complaint deleted' } });
};

// ── POST /api/v1/complaints/:id/attachments ───────────────────────────────────
exports.uploadAttachments = async (req, res) => {
  const files = req.files || [];
  if (!files.length) return res.status(400).json({ success: false, message: 'No files uploaded' });

  const paths = files.map(f => `/uploads/complaints/${f.filename}`);
  const complaint = await Complaint.findByIdAndUpdate(
    req.params.id,
    { $push: { attachments: { $each: paths } } },
    { new: true }
  );

  if (!complaint) return res.status(404).json({ success: false, message: 'Not found' });
  res.json({ success: true, data: { attachments: complaint.attachments } });
};

// ── GET /api/v1/complaints/unassigned ─────────────────────────────────────────
exports.getUnassigned = async (req, res) => {
  const complaints = await Complaint.find({ assignedTo: null, status: 'pending' })
    .populate('student', 'name rollNo branch')
    .sort({ createdAt: -1 });
  res.json({ success: true, data: complaints });
};

// ── GET /api/v1/complaints/overdue ────────────────────────────────────────────
exports.getOverdue = async (req, res) => {
  const threeDaysAgo = new Date(Date.now() - 3 * 24 * 60 * 60 * 1000);
  const complaints = await Complaint.find({
    status: { $in: ['pending', 'in_progress'] },
    createdAt: { $lt: threeDaysAgo }
  }).populate('student assignedTo');
  res.json({ success: true, data: complaints });
};

// ── Helpers ───────────────────────────────────────────────────────────────────
async function createNotification(userId, { title, body, type, complaintId }) {
  await Notification.create({ recipient: userId, title, body, type, complaintId });
}

function statusToTitle(status) {
  const map = { pending: 'Pending', in_progress: 'In Progress', resolved: 'Resolved ✅' };
  return map[status] || status;
}
