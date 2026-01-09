// This file defines the routes for teacher-specific actions.
 
const express = require('express');
const router = express.Router();
const {
  createStudent,
  updateStudent,
  deleteStudent,
  takeAttendance,
  getAllStudents,
  getAttendanceByDate,
  getClasses,
} = require('../controllers/teacher.controller');
const { protect, isTeacher } = require('../middleware/auth.middleware');

// @desc    Get all distinct class names for the authenticated teacher
router.get('/classes', [protect, isTeacher], getClasses);

// @desc    Get attendance for all students of a teacher on a specific date and class
router.get('/attendance', [protect, isTeacher], getAttendanceByDate);

// @desc    Get all students for a specific class (optional)

router.get('/students', [protect, isTeacher], getAllStudents);


// @desc    Create a new student
router.post('/students', [protect, isTeacher], createStudent);

// @desc    Update a student's information
router.put('/students/:id', [protect, isTeacher], updateStudent);

// @desc    Delete a student
router.delete('/students/:id', [protect, isTeacher], deleteStudent);

// @desc    Record attendance for students in a specific class
router.post('/attendance', [protect, isTeacher], takeAttendance);

module.exports = router;