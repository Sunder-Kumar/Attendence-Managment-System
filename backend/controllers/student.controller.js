/**
 * This file contains the logic for handling student-specific actions,
 * and ensures that a student can only access their own data.
 */

const Attendance = require('../models/attendance.model');

/**
 * Retrieves all attendance records for the logged-in student.
 * It checks that the authenticated user is a student and that 
 * 
 * @param {object} req 
 * @param {object} res 
 */
const getStudentAttendance = async (req, res) => {
  const { studentId } = req.params;
  const loggedInUserId = req.user.id;

  // Authorization check: Ensure the logged-in user is requesting their own attendance
  if (parseInt(studentId, 10) !== loggedInUserId) {
    return res.status(403).json({ message: "Forbidden: You can only view your own attendance records." });
  }

  try {
    const attendanceRecords = await Attendance.findByStudentId(studentId);
    if (!attendanceRecords) {
      // This case is unlikely if the student exists, more likely to return an empty array.
      return res.status(404).json({ message: `No attendance records found for student ID ${studentId}.` });
    }

    res.status(200).json(attendanceRecords);
  } catch (error) {
    console.error(`Error retrieving attendance for student [${studentId}]:`, error);
    res.status(500).json({ message: 'Server error while retrieving attendance' });
  }
};

module.exports = {
  getStudentAttendance,
};