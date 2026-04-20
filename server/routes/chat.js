const express = require('express');
const router  = express.Router();
const ctrl    = require('../controllers/otherControllers');
const { protect }   = require('../middleware/auth');
const { roleCheck } = require('../middleware/roleCheck');
const upload        = require('../config/multer');

// Chat
router.get('/:complaintId/messages',    protect, ctrl.getMessages);
router.post('/:complaintId/messages',   protect, ctrl.sendMessage);
router.put('/:complaintId/read',        protect, ctrl.markMessagesRead);
router.post('/:complaintId/attachments', protect, upload.single('file'), ctrl.sendChatAttachment);

module.exports = router;
