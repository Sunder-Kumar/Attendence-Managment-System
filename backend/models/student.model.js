/**
 * This file contains the data access logic for student-related database operations.
 * It provides functions for creating, finding, updating, and deleting students.
 */

const db = require('../config/db');

/**
 * @param {string} rollNo
 * @returns {Promise<object|null>} The student object or null if not found.
 */
const findByRollNo = async (rollNo) => {
  const query = {
    text: 'SELECT * FROM students WHERE roll_no = $1',
    values: [rollNo],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0] || null;
  } catch (error) {
    console.error(`Error finding student by roll_no [${rollNo}]:`, error);
    throw error;
  }
};

/**
 * Finds a student by their ID.
 * @param {number} id 
 * @returns {Promise<object|null>}
 */
const findById = async (id) => {
    const query = {
        text: 'SELECT id, name, roll_no, class_name FROM students WHERE id = $1',
        values: [id],
    };
    try {
        const { rows } = await db.query(query);
        return rows[0] || null;
    } catch (error) {
        console.error(`Error finding student by ID [${id}]:`, error);
        throw error;
    }
};

/**
 * Creates a new student in the database.
 * @param {object} studentData 
 * @param {string} studentData.name 
 * @param {string} studentData.roll_no 
 * @param {string} studentData.class_name 
 * @param {string} studentData.password 
 * @returns {Promise<object>}
 */
const create = async ({ name, roll_no, class_name, password, teacher_id }) => {
  const password_hash = password;

  const query = {
    text: 'INSERT INTO students (name, roll_no, class_name, password_hash, teacher_id) VALUES ($1, $2, $3, $4, $5) RETURNING id, name, roll_no, class_name',
    values: [name, roll_no, class_name, password_hash, teacher_id],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0];
  } catch (error) {
    console.error(`Error creating student [${roll_no}]:`, error);
    throw error;
  }
};

/**
 * Updates an existing student's information.
 * @param {number} id 
 * @param {object} studentData
 * @param {string} studentData.name 
 * @param {string} studentData.roll_no
 * @param {string} studentData.class_name 
 * @returns {Promise<object|null>} 
 */
const update = async (id, { name, roll_no, class_name }) => {
  const query = {
    text: 'UPDATE students SET name = $1, roll_no = $2, class_name = $3 WHERE id = $4 RETURNING id, name, roll_no, class_name',
    values: [name, roll_no, class_name, id],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0] || null;
  } catch (error) {
    console.error(`Error updating student [${id}]:`, error);
    throw error;
  }
};

/**
 * Deletes a student from the database.
 * @param {number} id 
 * @returns {Promise<object|null>} 
 */
const remove = async (id) => {
  const query = {
    text: 'DELETE FROM students WHERE id = $1 RETURNING id, name',
    values: [id],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0] || null;
  } catch (error) {
    console.error(`Error deleting student [${id}]:`, error);
    throw error;
  }
};

/**
 * Finds all students associated with a specific teacher.
 * @param {number} teacherId
 * @returns {Promise<Array>}
 */
const findByTeacherId = async (teacherId) => {
    const query = {
        text: 'SELECT id, name, roll_no, class_name FROM students WHERE teacher_id = $1 ORDER BY name ASC',
        values: [teacherId],
    };
    try {
        const { rows } = await db.query(query);
        return rows;
    } catch (error) {
        console.error(`Error finding students for teacher [${teacherId}]:`, error);
        throw error;
    }
};

/**
 * Finds all distinct class names associated with a specific teacher.
 * @param {number} teacherId 
 * @returns {Promise<Array<string>>}
 */
const findClassesByTeacherId = async (teacherId) => {
    const query = {
        text: 'SELECT DISTINCT class_name FROM students WHERE teacher_id = $1 ORDER BY class_name ASC',
        values: [teacherId],
    };
    try {
        const { rows } = await db.query(query);
        return rows.map(row => row.class_name);
    } catch (error) {
        console.error(`Error finding classes for teacher [${teacherId}]:`, error);
        throw error;
    }
};

/**
 * Finds a student by their roll number, teacher ID and class name.
 * @param {string} rollNo 
 * @param {number} teacherId 
 * @param {string} class_name 
 * @returns {Promise<object|null>}
 */
const findByRollNoAndTeacherIdAndClassName = async (rollNo, teacherId, class_name) => {
    const query = {
        text: 'SELECT * FROM students WHERE roll_no = $1 AND teacher_id = $2 AND class_name = $3',
        values: [rollNo, teacherId, class_name],
    };
    try {
        const { rows } = await db.query(query);
        return rows[0] || null;
    } catch (error) {
        console.error(`Error finding student by roll_no [${rollNo}] for teacher [${teacherId}] in class [${class_name}]:`, error);
        throw error;
    }
};

/**
 * Finds a student by their ID, teacher ID and class name.
 * @param {number} id 
 * @param {number} teacherId
 * @param {string} class_name 
 * @returns {Promise<object|null>}
 */
const findByIdAndTeacherIdAndClassName = async (id, teacherId, class_name) => {
    const query = {
        text: 'SELECT id, name, roll_no, class_name FROM students WHERE id = $1 AND teacher_id = $2 AND class_name = $3',
        values: [id, teacherId, class_name],
    };
    try {
        const { rows } = await db.query(query);
        return rows[0] || null;
    } catch (error) {
        console.error(`Error finding student by ID [${id}] for teacher [${teacherId}] in class [${class_name}]:`, error);
        throw error;
    }
};

/**
 * Finds all students associated with a specific teacher and class.
 * @param {number} teacherId
 * @param {string} class_name 
 * @returns {Promise<Array>}
 */
const findByTeacherIdAndClassName = async (teacherId, class_name) => {
    const query = {
        text: 'SELECT id, name, roll_no, class_name FROM students WHERE teacher_id = $1 AND class_name = $2 ORDER BY name ASC',
        values: [teacherId, class_name],
    };
    try {
        const { rows } = await db.query(query);
        return rows;
    } catch (error) {
        console.error(`Error finding students for teacher [${teacherId}] in class [${class_name}]:`, error);
        throw error;
    }
};

module.exports = {
  findByRollNo,
  findById,
  create,
  update,
  remove,
  findByTeacherId,
  findClassesByTeacherId,
  findByRollNoAndTeacherIdAndClassName,
  findByIdAndTeacherIdAndClassName,
  findByTeacherIdAndClassName,
};
