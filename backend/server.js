/**
 * server.js
 *
 * This is the main entry point for the backend application.
 * It sets up the Express server, configures middleware, connects to the
 * database, defines routes, and starts listening for requests.
 */

// Load environment variables from .env file
require('dotenv').config();

const express = require('express');
const cors = require('cors');

// --- Route Imports ---
const authRoutes = require('./routes/auth.routes');
const teacherRoutes = require('./routes/teacher.routes');
const studentRoutes = require('./routes/student.routes');

// --- Initialize Express App ---
const app = express();

// --- Middleware ---
// Enable Cross-Origin Resource Sharing for all routes
app.use(cors());
// Parse incoming JSON requests
app.use(express.json());
// Parse URL-encoded data
app.use(express.urlencoded({ extended: true }));

// --- API Routes ---
// A simple health-check endpoint
app.get('/api', (req, res) => {
  res.json({ message: 'Welcome to the Student Attendance Management System API.' });
});

// Mount the routers for different parts of the API
app.use('/api/auth', authRoutes);
app.use('/api/teacher', teacherRoutes);
app.use('/api/student', studentRoutes);

// --- Global Error Handler (Optional but good practice) ---
app.use((err, req, res, next) => {
  console.error(err.stack);
  res.status(500).send('Something broke!');
});

// --- Start the Server ---
const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`Server is running on port ${PORT}.`);
  console.log(`Access the API at http://localhost:${PORT}`);
});
