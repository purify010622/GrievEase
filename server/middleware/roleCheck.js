/**
 * Role-based access control middleware.
 * Usage: router.get('/admin-only', protect, roleCheck('admin'), handler)
 *        router.get('/staff',      protect, roleCheck('faculty', 'admin'), handler)
 */
const roleCheck = (...roles) => {
  return (req, res, next) => {
    if (!req.user) {
      return res.status(401).json({ success: false, message: 'Unauthorized' });
    }
    if (!roles.includes(req.user.role)) {
      return res.status(403).json({
        success: false,
        message: `Access denied. Requires role: ${roles.join(' or ')}`
      });
    }
    next();
  };
};

module.exports = { roleCheck };
