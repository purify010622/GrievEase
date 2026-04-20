const express  = require('express');
const router   = express.Router();
const ctrl     = require('../controllers/authController');
const { protect } = require('../middleware/auth');

router.post('/login',              ctrl.login);
router.post('/verify-otp',         ctrl.verifyOtp);
router.post('/resend-otp',         ctrl.resendOtp);
router.post('/refresh-token',      ctrl.refreshToken);
router.post('/logout',             protect, ctrl.logout);
router.post('/change-password',    protect, ctrl.changePassword);
router.post('/register-fcm-token', protect, ctrl.registerFcmToken);

module.exports = router;
