const mongoose = require('mongoose');

// ─── Chat Message ─────────────────────────────────────────────────────────────
const MessageSchema = new mongoose.Schema({
  complaintId: { type: mongoose.Schema.Types.ObjectId, ref: 'Complaint', required: true, index: true },
  sender:      { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  message:     { type: String, required: true, trim: true, maxlength: 2000 },
  type:        { type: String, enum: ['text', 'image', 'file', 'system'], default: 'text' },
  attachmentUrl: { type: String, default: null },
  isRead:      { type: Boolean, default: false },
  readBy:      [{ type: mongoose.Schema.Types.ObjectId, ref: 'User' }],
}, { timestamps: true });

MessageSchema.index({ complaintId: 1, createdAt: 1 });

// ─── Notification ─────────────────────────────────────────────────────────────
const NotificationSchema = new mongoose.Schema({
  recipient:   { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  title:       { type: String, required: true },
  body:        { type: String, required: true },
  type:        { type: String, enum: ['status_update', 'message', 'announcement', 'general'], default: 'general' },
  isRead:      { type: Boolean, default: false },
  complaintId: { type: mongoose.Schema.Types.ObjectId, ref: 'Complaint', default: null },
  data:        { type: mongoose.Schema.Types.Mixed, default: {} },
}, { timestamps: true });

NotificationSchema.index({ recipient: 1, isRead: 1, createdAt: -1 });

// ─── Announcement ─────────────────────────────────────────────────────────────
const AnnouncementSchema = new mongoose.Schema({
  title:         { type: String, required: true, trim: true, maxlength: 200 },
  message:       { type: String, required: true, trim: true, maxlength: 5000 },
  targets:       [{ type: String, enum: ['all', 'students', 'faculty', 'specific_department'] }],
  department:    { type: String, default: null },
  status:        { type: String, enum: ['sent', 'scheduled', 'draft'], default: 'draft' },
  sentDate:      { type: Date, default: null },
  scheduledDate: { type: Date, default: null },
  seenByCount:   { type: Number, default: 0 },
  seenBy:        [{ type: mongoose.Schema.Types.ObjectId, ref: 'User' }],
  createdBy:     { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
}, { timestamps: true });

// ─── Subject / Syllabus ───────────────────────────────────────────────────────
const UnitSchema = new mongoose.Schema({
  unitNumber: { type: Number, required: true },
  title:      { type: String, required: true },
  topics:     { type: String, required: true },
  hours:      { type: Number, default: 8 },
}, { _id: false });

const SubjectSchema = new mongoose.Schema({
  name:          { type: String, required: true, trim: true },
  code:          { type: String, required: true, uppercase: true, unique: true },
  faculty:       { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  credits:       { type: Number, required: true },
  type:          { type: String, enum: ['core', 'elective', 'lab'], default: 'core' },
  semester:      { type: Number, required: true, min: 1, max: 8 },
  branch:        { type: String, required: true },
  internalTotal: { type: Number, default: 25 },
  externalTotal: { type: Number, default: 75 },
  color:         { type: String, default: '#5B4FE8' },
  units:         [UnitSchema],
}, { timestamps: true });

SubjectSchema.index({ semester: 1, branch: 1 });
SubjectSchema.index({ faculty: 1 });

module.exports = {
  Message:      mongoose.model('Message', MessageSchema),
  Notification: mongoose.model('Notification', NotificationSchema),
  Announcement: mongoose.model('Announcement', AnnouncementSchema),
  Subject:      mongoose.model('Subject', SubjectSchema),
};
