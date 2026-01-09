// This file defines the routes for student-specific actions.

const express = require('express');
const router = express.Router();
const { getStudentAttendance } = require('../controllers/student.controller');
const { protect, isStudent } = require('../middleware/auth.middleware');

// The controller contains an additional check to ensure req.user.id matches :studentId
router.get('/attendance/:studentId', [protect, isStudent], getStudentAttendance);

module.exports = router;