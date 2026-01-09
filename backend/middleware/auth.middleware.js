/**
 * This file contains middleware for handling authentication and authorization.
 */

const jwt = require('jsonwebtoken');
const Teacher = require('../models/teacher.model');
const Student = require('../models/student.model');

/**
 * Middleware to protect routes by verifying a JWT.
 * It checks for a token in the 'Authorization' header, verifies it,
 * and attaches the decoded user payload to the request object.
 *
 * @param {object} req 
 * @param {object} res
 * @param {function} next 
 */
const protect = async (req, res, next) => {
  let token;

  // Check for the token in the Authorization header
  if (req.headers.authorization && req.headers.authorization.startsWith('Bearer')) {
    try {
      // Get token from header
      token = req.headers.authorization.split(' ')[1];

      // Verify the token
      const decoded = jwt.verify(token, process.env.JWT_SECRET);

      if (decoded.role === 'teacher') {
        req.user = await Teacher.findById(decoded.id);
      } else if (decoded.role === 'student') {
        req.user = await Student.findById(decoded.id);
      }
      
      if (!req.user) {
        return res.status(401).json({ message: 'Not authorized, user not found' });
      }

      // Add role to the user object for easy access in authorization middleware
      req.user.role = decoded.role;

      next();
    } catch (error) {
      console.error('Token verification failed:', error);
      return res.status(401).json({ message: 'Not authorized, token failed' });
    }
  }

  if (!token) {
    return res.status(401).json({ message: 'Not authorized, no token' });
  }
};

/**
 * Middleware to authorize routes for teachers only.
 * This should be used *after* the `protect` middleware.
 *
 * @param {object} req
 * @param {object} res 
 * @param {function} next
 */
const isTeacher = (req, res, next) => {
  if (req.user && req.user.role === 'teacher') {
    next();
  } else {
    res.status(403).json({ message: 'Access denied. Teacher role required.' });
  }
};

/**
 * Middleware to authorize routes for students only.
 * This should be used *after* the `protect` middleware.
 *
 * @param {object} req 
 * @param {object} res 
 * @param {function} next
 */
const isStudent = (req, res, next) => {
  if (req.user && req.user.role === 'student') {
    next();
  } else {
    res.status(403).json({ message: 'Access denied. Student role required.' });
  }
};


module.exports = { protect, isTeacher, isStudent };