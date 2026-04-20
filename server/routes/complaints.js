const express = require('express');
const router  = express.Router();
const ctrl    = require('../controllers/complaintController');
const { protect }    = require('../middleware/auth');
const { roleCheck }  = require('../middleware/roleCheck');
const upload         = require('../config/multer');

// Specific routes BEFORE /:id to avoid conflicts
router.get('/unassigned', protect, roleCheck('admin'), ctrl.getUnassigned);
router.get('/overdue',    protect, roleCheck('admin'), ctrl.getOverdue);

router.route('/')
  .get(protect, ctrl.getComplaints)
  .post(protect, roleCheck('student', 'faculty'), ctrl.createComplaint);

router.route('/:id')
  .get(protect,    ctrl.getComplaintById)
  .delete(protect, ctrl.deleteComplaint);

router.put('/:id/status',        protect, roleCheck('faculty', 'admin'), ctrl.updateStatus);
router.put('/:id/assign',        protect, roleCheck('admin'),            ctrl.assignComplaint);
router.put('/:id/admin-remarks', protect, roleCheck('admin'),            ctrl.addAdminRemarks);
router.put('/:id/escalate',      protect, roleCheck('admin'),            ctrl.escalateComplaint);
router.post('/:id/attachments',  protect, upload.array('files', 3),     ctrl.uploadAttachments);

module.exports = router;
