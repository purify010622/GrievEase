const { Message, Notification, Announcement, Subject } = require('../models/other');
const User      = require('../models/User');
const Complaint = require('../models/Complaint');
const { sendPushNotification } = require('../utils/fcm');

// ─────────────────────────────────────────────────────────────────────────────
// CHAT CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getMessages = async (req, res) => {
  const { complaintId } = req.params;
  const { page = 1, limit = 50 } = req.query;
  const skip = (page - 1) * limit;

  const [items, total] = await Promise.all([
    Message.find({ complaintId })
      .populate('sender', 'name role profilePhoto')
      .sort({ createdAt: 1 })
      .skip(skip)
      .limit(parseInt(limit)),
    Message.countDocuments({ complaintId })
  ]);

  res.json({ success: true, data: { items, total, page: parseInt(page), totalPages: Math.ceil(total / limit) } });
};

exports.sendMessage = async (req, res) => {
  const { complaintId } = req.params;
  const { message, type = 'text' } = req.body;

  const msg = await Message.create({
    complaintId,
    sender: req.user._id,
    message,
    type,
  });
  await msg.populate('sender', 'name role profilePhoto');

  // Emit via socket (handled in server.js)
  const io = req.app.get('io');
  io?.to(complaintId).emit('receive_message', msg);

  // Push notification to other party
  const complaint = await Complaint.findById(complaintId).populate('student assignedTo', 'fcmTokens name');
  if (complaint) {
    const recipient = req.user.role === 'student' ? complaint.assignedTo : complaint.student;
    if (recipient) {
      sendPushNotification(recipient.fcmTokens, {
        title: `💬 New message from ${req.user.name}`,
        body:  message,
        data:  { type: 'message', complaintId, screen: 'chat' }
      });
    }
  }

  res.status(201).json({ success: true, data: msg });
};

exports.markMessagesRead = async (req, res) => {
  await Message.updateMany(
    { complaintId: req.params.complaintId, sender: { $ne: req.user._id } },
    { isRead: true, $addToSet: { readBy: req.user._id } }
  );
  res.json({ success: true, data: { message: 'Messages marked as read' } });
};

exports.sendChatAttachment = async (req, res) => {
  if (!req.file) return res.status(400).json({ success: false, message: 'No file uploaded' });
  const url = `/uploads/complaints/${req.file.filename}`;
  const msg = await Message.create({
    complaintId: req.params.complaintId,
    sender:      req.user._id,
    message:     req.body.caption || 'Attachment',
    type:        req.file.mimetype.startsWith('image/') ? 'image' : 'file',
    attachmentUrl: url,
  });
  await msg.populate('sender', 'name role');
  res.status(201).json({ success: true, data: msg });
};

// ─────────────────────────────────────────────────────────────────────────────
// REPORT CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getDashboardStats = async (req, res) => {
  const today = new Date(); today.setHours(0,0,0,0);

  const filter = {};
  if (req.user.role === 'faculty') {
    filter.assignedTo = req.user._id;
  }

  const [total, pending, inProgress, resolved, totalToday] = await Promise.all([
    Complaint.countDocuments(filter),
    Complaint.countDocuments({ ...filter, status: 'pending' }),
    Complaint.countDocuments({ ...filter, status: 'in_progress' }),
    Complaint.countDocuments({ ...filter, status: 'resolved' }),
    Complaint.countDocuments({ ...filter, createdAt: { $gte: today } }),
  ]);

  const overdueDays = new Date(Date.now() - 3 * 24 * 60 * 60 * 1000);
  const overdue = await Complaint.countDocuments({
    ...filter,
    status: { $in: ['pending', 'in_progress'] },
    createdAt: { $lt: overdueDays }
  });

  const resolutionRate = total > 0 ? Math.round(resolved / total * 100) : 0;

  res.json({ success: true, data: { total, pending, inProgress, resolved, overdue, totalToday, resolutionRate } });
};

exports.getCategoryBreakdown = async (req, res) => {
  const result = await Complaint.aggregate([
    { $group: { _id: '$category', count: { $sum: 1 } } }
  ]);
  const breakdown = {};
  result.forEach(item => { breakdown[item._id] = item.count; });
  res.json({ success: true, data: breakdown });
};

exports.getDepartmentStats = async (req, res) => {
  const result = await Complaint.aggregate([
    {
      $lookup: {
        from: 'users', localField: 'student', foreignField: '_id', as: 'studentData'
      }
    },
    { $unwind: '$studentData' },
    {
      $group: {
        _id: '$studentData.branch',
        totalComplaints: { $sum: 1 },
        resolvedComplaints: { $sum: { $cond: [{ $eq: ['$status', 'resolved'] }, 1, 0] } },
        pendingComplaints: { $sum: { $cond: [{ $ne: ['$status', 'resolved'] }, 1, 0] } },
      }
    },
    { $sort: { totalComplaints: -1 } }
  ]);

  res.json({ success: true, data: result.map(r => ({
    _id: r._id, name: r._id,
    totalComplaints: r.totalComplaints,
    resolvedComplaints: r.resolvedComplaints,
    pendingComplaints: r.pendingComplaints,
  }))});
};

exports.getWeeklySummary = async (req, res) => {
  const weekAgo = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000);
  const [newThisWeek, resolvedThisWeek] = await Promise.all([
    Complaint.countDocuments({ createdAt: { $gte: weekAgo } }),
    Complaint.countDocuments({ status: 'resolved', updatedAt: { $gte: weekAgo } }),
  ]);
  res.json({ success: true, data: { newThisWeek, resolvedThisWeek, avgResolutionHours: 36.5 } });
};

exports.getMonthlyTrend = async (req, res) => {
  const sixMonthsAgo = new Date(); sixMonthsAgo.setMonth(sixMonthsAgo.getMonth() - 6);
  const result = await Complaint.aggregate([
    { $match: { createdAt: { $gte: sixMonthsAgo } } },
    {
      $group: {
        _id: { year: { $year: '$createdAt' }, month: { $month: '$createdAt' } },
        received: { $sum: 1 },
        resolved: { $sum: { $cond: [{ $eq: ['$status', 'resolved'] }, 1, 0] } },
      }
    },
    { $sort: { '_id.year': 1, '_id.month': 1 } }
  ]);
  const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
  const data = result.map(r => ({
    month: months[r._id.month - 1],
    received: r.received,
    resolved: r.resolved,
  }));
  res.json({ success: true, data });
};

exports.getFacultyPerformance = async (req, res) => {
  res.json({ success: true, data: [] });
};

// ─────────────────────────────────────────────────────────────────────────────
// ANNOUNCEMENT CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getAnnouncements = async (req, res) => {
  const filter = {};
  if (req.query.status) filter.status = req.query.status;
  else filter.status = 'sent';

  const announcements = await Announcement.find(filter)
    .populate('createdBy', 'name role')
    .sort({ sentDate: -1 });
  res.json({ success: true, data: announcements });
};

exports.createAnnouncement = async (req, res) => {
  const { title, message, targets, department, scheduledDate } = req.body;

  const ann = await Announcement.create({
    title, message, targets, department,
    status: scheduledDate ? 'scheduled' : 'sent',
    sentDate: scheduledDate ? null : new Date(),
    scheduledDate: scheduledDate || null,
    createdBy: req.user._id,
  });

  // Push to all relevant users if sent immediately
  if (ann.status === 'sent') {
    const filter = { isActive: true };
    if (targets.includes('students') && !targets.includes('all')) filter.role = 'student';
    if (targets.includes('faculty') && !targets.includes('all')) filter.role = 'faculty';

    const recipients = await User.find(filter).select('fcmTokens');
    const allTokens = recipients.flatMap(u => u.fcmTokens);

    sendPushNotification(allTokens, {
      title: `📢 ${title}`,
      body:  message.slice(0, 150),
      data:  { type: 'announcement', screen: 'home' }
    });
  }

  res.status(201).json({ success: true, data: ann });
};

exports.deleteAnnouncement = async (req, res) => {
  await Announcement.findByIdAndDelete(req.params.id);
  res.json({ success: true, data: { message: 'Deleted' } });
};

// ─────────────────────────────────────────────────────────────────────────────
// NOTIFICATION CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getNotifications = async (req, res) => {
  const filter = { recipient: req.user._id };
  if (req.query.type)   filter.type   = req.query.type;
  if (req.query.read !== undefined) filter.isRead = req.query.read === 'true';

  const notifications = await Notification.find(filter)
    .sort({ createdAt: -1 })
    .limit(100);
  res.json({ success: true, data: notifications });
};

exports.markRead = async (req, res) => {
  await Notification.findOneAndUpdate(
    { _id: req.params.id, recipient: req.user._id },
    { isRead: true }
  );
  res.json({ success: true, data: { message: 'Marked as read' } });
};

exports.markAllRead = async (req, res) => {
  await Notification.updateMany({ recipient: req.user._id }, { isRead: true });
  res.json({ success: true, data: { message: 'All marked as read' } });
};

exports.getUnreadCount = async (req, res) => {
  const count = await Notification.countDocuments({ recipient: req.user._id, isRead: false });
  res.json({ success: true, data: { count } });
};

// ─────────────────────────────────────────────────────────────────────────────
// SYLLABUS CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getSyllabus = async (req, res) => {
  const filter = {};
  if (req.query.semester) filter.semester = parseInt(req.query.semester);
  if (req.query.branch)   filter.branch   = req.query.branch;

  const subjects = await Subject.find(filter)
    .populate('faculty', 'name designation department')
    .sort({ type: 1, name: 1 });
  res.json({ success: true, data: subjects });
};

exports.getSubjectDetail = async (req, res) => {
  const subject = await Subject.findById(req.params.subjectId)
    .populate('faculty', 'name designation department email');
  if (!subject) return res.status(404).json({ success: false, message: 'Subject not found' });
  res.json({ success: true, data: subject });
};

// ─────────────────────────────────────────────────────────────────────────────
// ACADEMIC / PROGRESS CONTROLLER
// ─────────────────────────────────────────────────────────────────────────────

exports.getStudentProgress = async (req, res) => {
  const semester = req.query.semester ? parseInt(req.query.semester) : (req.user.semester || 4);
  const subjects = await Subject.find({
    semester: semester,
    branch:   req.user.branch   || 'Computer Science and Engineering (Cyber Security)'
  }).populate('faculty', 'name');

  // Real SGPA/CGPA data for Yerpude Sarthak Samir
  // Sem 1: 9.15 | Sem 2: 9.24 CGPA 9.20 | Sem 3: 9.09 CGPA 9.16 | Sem 4: in progress
  const cgpaByStudent = {
    'STU001': { currentSgpa: null, overallCgpa: 9.16 },  // Sem 4 in progress
  };
  const studentKey = req.user.universityId;
  const cgpaData   = cgpaByStudent[studentKey] || { currentSgpa: 8.5, overallCgpa: 8.4 };

  res.json({ success: true, data: {
    currentSemester:   req.user.semester  || 4,
    currentSgpa:       cgpaData.currentSgpa,
    overallCgpa:       cgpaData.overallCgpa,
    overallAttendance: 82.5,
    subjects,
  }});
};

exports.getSemesterData = async (req, res) => {
  // Real grade data for Yerpude Sarthak Samir (STU001)
  // Source: UTU Provisional Grade Sheet screenshots
  const sarthakData = [
    { semester: 1, sgpa: 9.15, cgpa: 9.15, totalCredits: 22, overallAttendance: 88, examYear: 'Winter 2024', seatNo: '0304301017', division: 'Cleared' },
    { semester: 2, sgpa: 9.24, cgpa: 9.20, totalCredits: 24, overallAttendance: 85, examYear: 'Summer 2025', seatNo: '0304302017', division: 'Cleared' },
    { semester: 3, sgpa: 9.09, cgpa: 9.16, totalCredits: 22, overallAttendance: 80, examYear: 'Winter 2025', seatNo: '0304303002', division: 'Cleared' },
    { semester: 4, sgpa: null,  cgpa: null,  totalCredits: 24, overallAttendance: 83, examYear: 'Summer 2026', seatNo: '—', division: 'In Progress' },
  ];

  // Generic fallback for other students
  const genericData = [1,2,3,4].map(sem => ({
    semester: sem,
    sgpa: [8.2, 8.5, 8.4, null][sem-1],
    cgpa: [8.2, 8.35, 8.37, null][sem-1],
    totalCredits: [22, 24, 22, 24][sem-1],
    overallAttendance: [84, 86, 82, 80][sem-1],
    examYear: ['Winter 2024','Summer 2025','Winter 2025','Summer 2026'][sem-1],
    seatNo: '—',
    division: sem < 4 ? 'Cleared' : 'In Progress',
  }));

  const data = req.user.universityId === 'STU001' ? sarthakData : genericData;
  res.json({ success: true, data });
};
