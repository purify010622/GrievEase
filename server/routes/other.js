const express = require('express');
const router  = express.Router();
const ctrl    = require('../controllers/otherControllers');
const { protect }   = require('../middleware/auth');
const { roleCheck } = require('../middleware/roleCheck');

// ── Reports (admin only) ─────────────────────────────────────────────────────
// Support BOTH /dashboard-stats AND /reports/dashboard-stats (Android app uses /reports/ prefix)
router.get('/dashboard-stats',          protect, roleCheck('admin', 'faculty'), ctrl.getDashboardStats);
router.get('/reports/dashboard-stats',  protect, roleCheck('admin', 'faculty'), ctrl.getDashboardStats);
router.get('/category-breakdown',       protect, roleCheck('admin'), ctrl.getCategoryBreakdown);
router.get('/reports/category-breakdown', protect, roleCheck('admin'), ctrl.getCategoryBreakdown);
router.get('/department-stats',         protect, roleCheck('admin'), ctrl.getDepartmentStats);
router.get('/reports/department-stats', protect, roleCheck('admin'), ctrl.getDepartmentStats);
router.get('/weekly-summary',           protect, roleCheck('admin'), ctrl.getWeeklySummary);
router.get('/reports/weekly-summary',   protect, roleCheck('admin'), ctrl.getWeeklySummary);
router.get('/monthly-trend',            protect, roleCheck('admin'), ctrl.getMonthlyTrend);
router.get('/reports/monthly-trend',    protect, roleCheck('admin'), ctrl.getMonthlyTrend);
router.get('/faculty-performance',      protect, roleCheck('admin'), ctrl.getFacultyPerformance);
router.get('/reports/faculty-performance', protect, roleCheck('admin'), ctrl.getFacultyPerformance);

// ── Announcements ─────────────────────────────────────────────────────────────
router.get('/announcements',        protect, ctrl.getAnnouncements);
router.post('/announcements',       protect, roleCheck('admin'), ctrl.createAnnouncement);
router.delete('/announcements/:id', protect, roleCheck('admin'), ctrl.deleteAnnouncement);

// ── Notifications ─────────────────────────────────────────────────────────────
router.get('/notifications',              protect, ctrl.getNotifications);
router.put('/notifications/read-all',     protect, ctrl.markAllRead);
router.get('/notifications/unread-count', protect, ctrl.getUnreadCount);
router.put('/notifications/:id/read',     protect, ctrl.markRead);

// ── Syllabus ──────────────────────────────────────────────────────────────────
router.get('/syllabus',            protect, ctrl.getSyllabus);
router.get('/syllabus/:subjectId', protect, ctrl.getSubjectDetail);

// ── Academic progress (student) ───────────────────────────────────────────────
// Support both /academic/... and direct /progress for flexibility
router.get('/academic/progress',      protect, ctrl.getStudentProgress);
router.get('/academic/semester-data', protect, ctrl.getSemesterData);

module.exports = router;
