const express = require('express');
const router  = express.Router();
const ctrl    = require('../controllers/userController');
const { protect }   = require('../middleware/auth');
const { roleCheck } = require('../middleware/roleCheck');
const upload        = require('../config/multer');

router.get('/me',    protect, ctrl.getMyProfile);
router.put('/me',    protect, ctrl.updateMyProfile);
router.post('/me/profile-photo', protect, upload.single('photo'), ctrl.uploadProfilePhoto);

// Admin-only
router.get('/students',       protect, roleCheck('admin', 'faculty'), ctrl.getAllStudents);
router.get('/faculty',        protect, roleCheck('admin'),            ctrl.getAllFaculty);
router.get('/faculty/pending', protect, roleCheck('admin'),           ctrl.getPendingApprovals);
router.get('/faculty/stats',   protect, roleCheck('admin'),           ctrl.getFacultyStats);

router.put('/:id/approve',    protect, roleCheck('admin'), ctrl.approveUser);
router.put('/:id/deactivate', protect, roleCheck('admin'), ctrl.deactivateUser);

module.exports = router;
