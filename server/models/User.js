const mongoose = require('mongoose');
const bcrypt   = require('bcryptjs');

/**
 * STEP 10 — MongoDB Schema Design
 *
 * Single Users collection with role field (student/faculty/admin).
 * Mongoose discriminators are NOT used — the role field switches
 * which optional fields are populated, keeping the schema simple.
 */
const OtpSchema = new mongoose.Schema({
  code:      { type: String, required: true },
  expiresAt: { type: Date, required: true },
  verified:  { type: Boolean, default: false },
});

const UserSchema = new mongoose.Schema({
  // ── Core fields (all roles) ───────────────────────────────────────────────
  universityId: { type: String, required: true, unique: true, trim: true, uppercase: true },
  name:         { type: String, required: true, trim: true },
  email:        { type: String, required: true, unique: true, trim: true, lowercase: true },
  phone:        { type: String, required: true, trim: true },
  password:     { type: String, required: true, select: false },
  role:         { type: String, enum: ['student', 'faculty', 'admin'], required: true },
  profilePhoto: { type: String, default: null },
  isActive:     { type: Boolean, default: false },   // Admin approves on first login

  // ── OTP ─────────────────────────────────────────────────────────────────
  otp:          { type: OtpSchema, select: false },

  // ── FCM Tokens (for push notifications) ──────────────────────────────────
  fcmTokens:    [{ type: String }],

  // ── Refresh tokens (stored hashed) ───────────────────────────────────────
  refreshToken: { type: String, select: false },

  // ── Student-specific ─────────────────────────────────────────────────────
  rollNo:       { type: String, sparse: true, uppercase: true },
  branch:       { type: String },
  division:     { type: String },
  semester:     { type: Number, min: 1, max: 8 },
  academicYear: { type: String },

  // ── Faculty-specific ─────────────────────────────────────────────────────
  employeeId:   { type: String, sparse: true, uppercase: true },
  designation:  { type: String },
  department:   { type: String },
  joiningDate:  { type: String },
  subjectsAssigned: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Subject' }],

}, { timestamps: true });

// ─── Hooks ────────────────────────────────────────────────────────────────────
UserSchema.pre('save', async function (next) {
  if (!this.isModified('password')) return next();
  this.password = await bcrypt.hash(this.password, 12);
  next();
});

// ─── Instance methods ─────────────────────────────────────────────────────────
UserSchema.methods.comparePassword = async function (candidatePassword) {
  return bcrypt.compare(candidatePassword, this.password);
};

UserSchema.methods.generateOtp = function () {
  const code = Math.floor(100000 + Math.random() * 900000).toString();
  this.otp = {
    code,
    expiresAt: new Date(Date.now() + 10 * 60 * 1000), // 10 minutes
    verified: false,
  };
  return code;
};

UserSchema.methods.verifyOtp = function (code) {
  if (!this.otp) return false;
  if (this.otp.verified) return false;
  if (new Date() > this.otp.expiresAt) return false;
  return this.otp.code === code;
};

// ─── Safe JSON (excludes password, otp, refreshToken) ─────────────────────────
UserSchema.methods.toSafeJSON = function () {
  const obj = this.toObject();
  delete obj.password;
  delete obj.otp;
  delete obj.refreshToken;
  delete obj.fcmTokens;
  obj._id = obj._id.toString();
  return obj;
};

// ─── Indexes ──────────────────────────────────────────────────────────────────
UserSchema.index({ role: 1, isActive: 1 });
UserSchema.index({ branch: 1, semester: 1 });
UserSchema.index({ department: 1 });

module.exports = mongoose.model('User', UserSchema);
