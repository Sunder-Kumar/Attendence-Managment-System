 /* * This file contains the data access logic for teacher-related database operations.
 * It exports functions that perform CRUD operations on the 'teachers' table.
 */

const db = require('../config/db');

/**
 * @param {string} email - The email of the teacher to find.
 * @returns {Promise<object|null>} A promise that resolves to the teacher object or null if not found.
 */
const findByEmail = async (email) => {
  const query = {
    text: 'SELECT * FROM teachers WHERE email = $1',
    values: [email],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0] || null;
  } catch (error) {
    console.error(`Error finding teacher by email [${email}]:`, error);
    throw error;
  }
};

/**
 * Finds a teacher by their ID.
 * @param {number} id - The ID of the teacher to find.
 * @returns {Promise<object|null>}
 */
const findById = async (id) => {
  const query = {
    text: 'SELECT id, name, email FROM teachers WHERE id = $1',
    values: [id],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0] || null;
  } catch (error) {
    console.error(`Error finding teacher by ID [${id}]:`, error);
    throw error;
  }
};

/**
 * Creates a new teacher in the database.
 * @param {object} teacherData 
 * @param {string} teacherData.name 
 * @param {string} teacherData.email
 * @param {string} teacherData.password
 * @returns {Promise<object>}
 */
const create = async ({ name, email, password }) => {

  const password_hash = password;

  const query = {
    text: 'INSERT INTO teachers (name, email, password_hash) VALUES ($1, $2, $3) RETURNING id, name, email',
    values: [name, email, password_hash],
  };
  try {
    const { rows } = await db.query(query);
    return rows[0];
  } catch (error) {
    console.error(`Error creating teacher [${email}]:`, error);
    throw error;
  }
};

module.exports = {
  findByEmail,
  findById,
  create,
};
