
// These endpoints are public and are used for logging in teachers and students.

const express = require('express');
const router = express.Router();
const { teacherLogin, studentLogin, teacherRegister } = require('../controllers/auth.controller');

router.post('/teacher/login', teacherLogin);

router.post('/teacher/register', teacherRegister);

router.post('/student/login', studentLogin);

module.exports = router;
