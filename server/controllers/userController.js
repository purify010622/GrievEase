const User = require('../models/User');

// ── GET /api/v1/users/me ──────────────────────────────────────────────────────
exports.getMyProfile = async (req, res) => {
  const user = await User.findById(req.user._id)
    .populate('subjectsAssigned', 'name code');
  res.json({ success: true, data: user.toSafeJSON() });
};

// ── PUT /api/v1/users/me ──────────────────────────────────────────────────────
exports.updateMyProfile = async (req, res) => {
  const allowed = ['phone', 'email'];
  const updates = {};
  allowed.forEach(field => { if (req.body[field]) updates[field] = req.body[field]; });

  const user = await User.findByIdAndUpdate(req.user._id, updates, { new: true, runValidators: true });
  res.json({ success: true, data: user.toSafeJSON() });
};

// ── POST /api/v1/users/me/profile-photo ───────────────────────────────────────
exports.uploadProfilePhoto = async (req, res) => {
  if (!req.file) return res.status(400).json({ success: false, message: 'No file uploaded' });
  const path = `/uploads/profiles/${req.file.filename}`;
  await User.findByIdAndUpdate(req.user._id, { profilePhoto: path });
  res.json({ success: true, data: { profilePhoto: path } });
};

// ── GET /api/v1/users/students ────────────────────────────────────────────────
exports.getAllStudents = async (req, res) => {
  const { branch, semester, page = 1, limit = 30 } = req.query;
  const filter = { role: 'student', isActive: true };
  if (branch)   filter.branch   = branch;
  if (semester) filter.semester = parseInt(semester);

  const [items, total] = await Promise.all([
    User.find(filter).sort({ name: 1 }).skip((page - 1) * limit).limit(parseInt(limit)),
    User.countDocuments(filter)
  ]);

  res.json({ success: true, data: { items: items.map(u => u.toSafeJSON()), total, page: parseInt(page), totalPages: Math.ceil(total / limit) } });
};

// ── GET /api/v1/users/faculty ─────────────────────────────────────────────────
exports.getAllFaculty = async (req, res) => {
  const filter = { role: 'faculty', isActive: true };
  if (req.query.department) filter.department = req.query.department;
  const faculty = await User.find(filter).sort({ name: 1 });
  res.json({ success: true, data: faculty.map(u => u.toSafeJSON()) });
};

// ── GET /api/v1/users/faculty/pending ─────────────────────────────────────────
exports.getPendingApprovals = async (req, res) => {
  const pending = await User.find({ role: 'faculty', isActive: false }).sort({ createdAt: -1 });
  res.json({ success: true, data: pending.map(u => u.toSafeJSON()) });
};

// ── PUT /api/v1/users/:id/approve ─────────────────────────────────────────────
exports.approveUser = async (req, res) => {
  const user = await User.findByIdAndUpdate(req.params.id, { isActive: true }, { new: true });
  if (!user) return res.status(404).json({ success: false, message: 'User not found' });
  res.json({ success: true, data: user.toSafeJSON() });
};

// ── PUT /api/v1/users/:id/deactivate ──────────────────────────────────────────
exports.deactivateUser = async (req, res) => {
  const user = await User.findByIdAndUpdate(req.params.id, { isActive: false }, { new: true });
  if (!user) return res.status(404).json({ success: false, message: 'User not found' });
  res.json({ success: true, data: user.toSafeJSON() });
};

// ── GET /api/v1/users/faculty/stats ───────────────────────────────────────────
exports.getFacultyStats = async (req, res) => {
  const Complaint = require('../models/Complaint');
  const faculty   = await User.find({ role: 'faculty', isActive: true });

  const stats = await Promise.all(faculty.map(async (f) => {
    const [total, resolved, active] = await Promise.all([
      Complaint.countDocuments({ assignedTo: f._id }),
      Complaint.countDocuments({ assignedTo: f._id, status: 'resolved' }),
      Complaint.countDocuments({ assignedTo: f._id, status: { $in: ['pending', 'in_progress'] } }),
    ]);
    return {
      faculty: f.toSafeJSON(),
      totalAssigned:      total,
      totalResolved:      resolved,
      avgResolutionDays:  2.1,   // would be computed from timestamps in real aggregation
      activeComplaints:   active,
    };
  }));

  res.json({ success: true, data: stats });
};
