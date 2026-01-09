/**
 * This file configures the PostgreSQL database connection pool.
 * It uses the 'pg' library and reads the database connection string
 * from the environment variables, ensuring that credentials are not hardcoded.
 */

const { Pool } = require('pg');
require('dotenv').config();


const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
  ssl: {
    rejectUnauthorized: false, // Required for Neon, but might need adjustment for other providers
  },
});

// Test the database connection.
pool.connect((err, client, release) => {
  if (err) {
    return console.error('Error acquiring client', err.stack);
  }
  console.log('Successfully connected to the PostgreSQL database.');
  release(); // Release the client back to the pool
});

// Export a query function to be used throughout the application.
// This encapsulates the client checkout and release logic.
module.exports = {
  query: (text, params) => pool.query(text, params),
};
