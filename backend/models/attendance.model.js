/**
 * attendance.model.js
 *
 * This file contains the data access logic for attendance-related database operations.
 * It provides functions for recording and retrieving student attendance.
 */

const db = require('../config/db');

/**
 * Creates or updates attendance records for one or more students, scoped by teacher and class.
 * @param {Array<object>} attendanceData 
 * @param {number} attendanceData[].student_id 
 * @param {string} attendanceData[].date 
 * @param {string} attendanceData[].status 
 * @param {number} teacherId 
 * @param {string} className
 * @returns {Promise<Array<object>>}
 */
const upsert = async (attendanceData, teacherId, className) => {
  const client = await db.query('BEGIN');

  try {
    const results = [];
    for (const record of attendanceData) {
      const { student_id, date, status } = record;
    
      const query = {
        text: `
          INSERT INTO attendance (student_id, date, status)
          VALUES ($1, $2, $3)
          ON CONFLICT (student_id, date) -- Assuming student_id and date uniquely identify an attendance record
          DO UPDATE SET status = EXCLUDED.status
          RETURNING id, student_id, date, status;
        `,
        values: [student_id, date, status],
      };
      const { rows } = await db.query(query);
      results.push(rows[0]);
    }
    await db.query('COMMIT');
    return results;
  } catch (error) {
    await db.query('ROLLBACK');
    console.error('Error during attendance upsert:', error);
    throw error;
  }
};


/**
 * Finds all attendance records for a specific student.
 * @param {number} studentId 
 * @returns {Promise<Array<object>>} 
 */
const findByStudentId = async (studentId) => {
  const query = {
    text: 'SELECT id, date, status FROM attendance WHERE student_id = $1 ORDER BY date DESC',
    values: [studentId],
  };
  try {
    const { rows } = await db.query(query);
    return rows;
  } catch (error) {
    console.error(`Error finding attendance for student [${studentId}]:`, error);
    throw error;
  }
};

/**
 * Finds all attendance records for a given list of students on a specific date and class.
 * @param {Array<number>} studentIds 
 * @param {string} date 
 * @param {string} className 
 * @returns {Promise<Array<object>>}
 */
const findForStudentsByDate = async (studentIds, date, className) => {
  if (!studentIds || studentIds.length === 0) {
    return [];
  }
  const query = {
    text: `
        SELECT a.student_id, a.status
        FROM attendance a
        JOIN students s ON a.student_id = s.id
        WHERE a.student_id = ANY($1::int[]) AND a.date = $2 AND s.class_name = $3
    `,
    values: [studentIds, date, className],
  };
  try {
    const { rows } = await db.query(query);
    return rows;
  } catch (error) {
    console.error(`Error finding attendance for students by date [${date}] in class [${className}]:`, error);
    throw error;
  }
};

module.exports = {
  upsert,
  findByStudentId,
  findForStudentsByDate,
};
