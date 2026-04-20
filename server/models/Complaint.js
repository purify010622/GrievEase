const mongoose = require('mongoose');

const TimelineNodeSchema = new mongoose.Schema({
  title:       { type: String, required: true },
  description: { type: String, default: '' },
  date:        { type: Date, default: Date.now },
  isCompleted: { type: Boolean, default: false },
  isCurrent:   { type: Boolean, default: false },
  performedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },
}, { _id: false });

const ComplaintSchema = new mongoose.Schema({
  // ── Core ──────────────────────────────────────────────────────────────────
  title:        { type: String, required: true, trim: true, maxlength: 200 },
  description:  { type: String, required: true, trim: true, maxlength: 2000 },
  category:     {
    type: String,
    enum: ['academic', 'infrastructure', 'faculty', 'general', 'hr_issue', 'salary_payroll', 'student_misconduct', 'other'],
    required: true
  },
  subCategory:  { type: String, trim: true },
  status:       {
    type: String,
    enum: ['pending', 'in_progress', 'resolved'],
    default: 'pending',
  },
  priority:     {
    type: String,
    enum: ['low', 'medium', 'high'],
    default: 'medium',
  },

  // ── Parties ───────────────────────────────────────────────────────────────
  student:      { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  assignedTo:   { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },

  // ── Metadata ──────────────────────────────────────────────────────────────
  attachments:      [{ type: String }],       // file paths / URLs
  chatUnreadCount:  { type: Number, default: 0 },
  adminRemarks:     { type: String, default: null },
  resolutionNotes:  { type: String, default: null },
  internalRemarks:  { type: String, default: null },  // visible only to admin
  isEscalated:      { type: Boolean, default: false },
  relatedSubject:   { type: mongoose.Schema.Types.ObjectId, ref: 'Subject', default: null },

  // ── Timeline (embedded status history) ────────────────────────────────────
  timeline: [TimelineNodeSchema],

}, { timestamps: true });

// ─── Hooks ────────────────────────────────────────────────────────────────────
ComplaintSchema.pre('save', function (next) {
  // Auto-add initial "Submitted" timeline node on creation
  if (this.isNew) {
    this.timeline = [{
      title: 'Submitted',
      description: 'Complaint registered successfully',
      date: new Date(),
      isCompleted: true,
      isCurrent: true,
    }];
  }
  next();
});

// ─── Indexes ──────────────────────────────────────────────────────────────────
ComplaintSchema.index({ student: 1, status: 1 });
ComplaintSchema.index({ assignedTo: 1, status: 1 });
ComplaintSchema.index({ status: 1, priority: 1 });
ComplaintSchema.index({ category: 1 });
ComplaintSchema.index({ createdAt: -1 });

module.exports = mongoose.model('Complaint', ComplaintSchema);
