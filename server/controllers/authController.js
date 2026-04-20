const User       = require('../models/User');
const { generateTokenPair, verifyRefreshToken } = require('../config/jwt');

// Helper: format user for Android response
const formatUser = (user) => user.toSafeJSON ? user.toSafeJSON() : user;

// ── POST /api/v1/auth/login ────────────────────────────────────────────────────
exports.login = async (req, res) => {
  const { universityId, password, role } = req.body;
  const user = await User.findOne({ universityId, role })
    .select('+password +otp');

  if (!user || !(await user.comparePassword(password))) {
    return res.status(401).json({ success: false, message: 'Invalid credentials' });
  }

  // Generate and save OTP
  const otpCode = user.generateOtp();
  await user.save();

  // In production: send OTP via SMS/email. In dev: return in body.
  console.log(`[OTP] ${user.name} (${user.universityId}): ${otpCode}`);

  res.json({
    success: true,
    message: `OTP sent to registered mobile/email (Dev: ${otpCode})`,
    data: {
      universityId: user.universityId,
      maskedEmail: maskEmail(user.email),
      // Only include OTP in dev for testing
      ...(process.env.NODE_ENV === 'development' && { devOtp: otpCode })
    }
  });
};

// ── POST /api/v1/auth/verify-otp ──────────────────────────────────────────────
exports.verifyOtp = async (req, res) => {
  const { universityId, otp } = req.body;

  const user = await User.findOne({ universityId }).select('+otp +refreshToken');
  if (!user) {
    return res.status(401).json({ success: false, message: 'User not found' });
  }

  if (!user.verifyOtp(otp)) {
    return res.status(401).json({ success: false, message: 'Invalid or expired OTP' });
  }

  // Mark OTP as used
  user.otp.verified = true;

  // Generate tokens
  const { accessToken, refreshToken } = generateTokenPair(user._id, user.role);
  user.refreshToken = refreshToken;
  user.isActive = true; // Activate account on first verified login
  await user.save();

  res.json({
    success: true,
    message: 'Login successful',
    data: {
      user:         formatUser(user),
      accessToken,
      refreshToken,
    }
  });
};

// ── POST /api/v1/auth/resend-otp ──────────────────────────────────────────────
exports.resendOtp = async (req, res) => {
  const { universityId } = req.body;
  const user = await User.findOne({ universityId }).select('+otp');
  if (!user) return res.status(404).json({ success: false, message: 'User not found' });

  const code = user.generateOtp();
  await user.save();

  console.log(`[OTP Resend] ${user.universityId}: ${code}`);

  res.json({
    success: true,
    message: 'OTP resent',
    data: { message: 'OTP sent successfully' }
  });
};

// ── POST /api/v1/auth/refresh-token ───────────────────────────────────────────
exports.refreshToken = async (req, res) => {
  const { refreshToken } = req.body;
  if (!refreshToken) {
    return res.status(401).json({ success: false, message: 'Refresh token required' });
  }

  try {
    const decoded = verifyRefreshToken(refreshToken);
    const user = await User.findById(decoded.id).select('+refreshToken');

    if (!user || user.refreshToken !== refreshToken) {
      return res.status(401).json({ success: false, message: 'Invalid refresh token' });
    }

    const tokens = generateTokenPair(user._id, user.role);
    user.refreshToken = tokens.refreshToken;
    await user.save();

    res.json({ success: true, data: tokens });
  } catch (err) {
    res.status(401).json({ success: false, message: 'Invalid or expired refresh token' });
  }
};

// ── POST /api/v1/auth/logout ──────────────────────────────────────────────────
exports.logout = async (req, res) => {
  await User.findByIdAndUpdate(req.user._id, { refreshToken: null });
  res.json({ success: true, data: { message: 'Logged out successfully' } });
};

// ── POST /api/v1/auth/change-password ─────────────────────────────────────────
exports.changePassword = async (req, res) => {
  const { currentPassword, newPassword } = req.body;
  const user = await User.findById(req.user._id).select('+password');

  if (!(await user.comparePassword(currentPassword))) {
    return res.status(401).json({ success: false, message: 'Current password is incorrect' });
  }

  user.password = newPassword;
  await user.save();
  res.json({ success: true, data: { message: 'Password changed successfully' } });
};

// ── POST /api/v1/auth/register-fcm-token ──────────────────────────────────────
exports.registerFcmToken = async (req, res) => {
  const { fcmToken } = req.body;
  await User.findByIdAndUpdate(req.user._id, {
    $addToSet: { fcmTokens: fcmToken }
  });
  res.json({ success: true, data: { message: 'FCM token registered' } });
};

// ── Helper ────────────────────────────────────────────────────────────────────
function maskEmail(email) {
  const [user, domain] = email.split('@');
  const masked = user.slice(0, 2) + '****' + user.slice(-1);
  return `${masked}@${domain}`;
}
