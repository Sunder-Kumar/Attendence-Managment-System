/**
 * This file contains the logic for handling user authentication.
 * It provides functions for logging in both teachers and students,
 * which involves validating credentials and issuing JSON Web Tokens (JWTs).
 */

const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const Teacher = require('../models/teacher.model');
const Student = require('../models/student.model');

/**
 * Generates a JWT for a given user ID and role.
 * @param {number} id 
 * @param {string} role 
 * @returns {string} The generated JWT.
 */
const generateToken = (id, role) => {
  return jwt.sign({ id, role }, process.env.JWT_SECRET, {
    expiresIn: '30d', // Token expires in 30 days
  });
};

/**
 * Handles teacher login.
 * It finds the teacher by email, compares the password hash, and returns a JWT.
 * @param {object} req 
 * @param {object} res 
 */
const teacherLogin = async (req, res) => {
  const { email, password } = req.body;

  // Basic validation
  if (!email || !password) {
    return res.status(400).json({ message: 'Please provide email and password' });
  }

  try {
    // Find teacher by email
    const teacher = await Teacher.findByEmail(email);
    if (!teacher) {
      return res.status(401).json({ message: 'Invalid credentials' });
    }

    // Compare passwords
    const isMatch = (password === teacher.password_hash);
    if (!isMatch) {
      return res.status(401).json({ message: 'Invalid credentials' });
    }

    // Generate token and send response
    const token = generateToken(teacher.id, 'teacher');
    res.status(200).json({
      message: 'Login successful',
      token,
      teacher: {
        id: teacher.id,
        name: teacher.name,
        email: teacher.email,
      },
    });
  } catch (error) {
    console.error('Teacher login error:', error);
    res.status(500).json({ message: 'Server error during teacher login' });
  }
};

/**
 * Handles student login.
 * It finds the student by roll number, compares the password hash, and returns a JWT.
 * @param {object} req
 * @param {object} res
 */
const studentLogin = async (req, res) => {
  const { roll_no, password } = req.body;

  // Basic validation
  if (!roll_no || !password) {
    return res.status(400).json({ message: 'Please provide roll number and password' });
  }

  try {
    // Find student by roll number
    const student = await Student.findByRollNo(roll_no);
    if (!student) {
      return res.status(401).json({ message: 'Invalid credentials' });
    }

    // Compare passwords
    const isMatch = (password === student.password_hash);
    if (!isMatch) {
      return res.status(401).json({ message: 'Invalid credentials' });
    }

    // Generate token and send response
    const token = generateToken(student.id, 'student');
    res.status(200).json({
      message: 'Login successful',
      token,
      student: {
        id: student.id,
        name: student.name,
        roll_no: student.roll_no,
        class_name: student.class_name,
      },
    });
  } catch (error) {
    console.error('Student login error:', error);
    res.status(500).json({ message: 'Server error during student login' });
  }
};

/**
 * Handles teacher registration.
 * It validates input, checks for existing users, creates a new teacher, and returns a JWT.
 * @param {object} req 
 * @param {object} res
 */
const teacherRegister = async (req, res) => {
  const { name, email, password } = req.body;

  // Basic validation
  if (!name || !email || !password) {
    return res.status(400).json({ message: 'Please provide name, email, and password' });
  }

  try {
    // Check if teacher already exists
    const existingTeacher = await Teacher.findByEmail(email);
    if (existingTeacher) {
      return res.status(409).json({ message: 'A teacher with this email already exists.' });
    }

    // Create new teacher
    const newTeacher = await Teacher.create({ name, email, password });

    // Generate token and send response
    const token = generateToken(newTeacher.id, 'teacher');
    res.status(201).json({
      message: 'Registration successful',
      token,
      teacher: newTeacher,
    });
  } catch (error) {
    console.error('Teacher registration error:', error);
    res.status(500).json({ message: 'Server error during teacher registration' });
  }
};

module.exports = {
  teacherLogin,
  studentLogin,
  teacherRegister,
};