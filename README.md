# Attendance Management System

This project is an Attendance Management System designed to help teachers manage student attendance efficiently. It consists of a mobile application for both teachers and students, and a robust backend API to handle data and business logic.

## Features

### Teacher Module (Android Application)
- **Authentication:** Secure teacher login and signup.
- **Dashboard:** Overview of classes and quick actions.
- **Class Management:** Select and manage different classes.
- **Student Management:** Add, edit, and view student details.
- **Attendance Marking:** Mark student attendance for specific dates.

### Student Module (Android Application)
- **Authentication:** Secure student login.
- **Dashboard:** View personal attendance records.

### Backend API
- RESTful API for managing teachers, students, and attendance records.
- User authentication and authorization using JWT.
- Database persistence using PostgreSQL.

## Technologies Used

### Backend
-   **Node.js:** JavaScript runtime environment.
-   **Express.js:** Web application framework for Node.js.
-   **PostgreSQL:** Relational database.
-   **`pg`:** PostgreSQL client for Node.js.
-   **`bcrypt`:** Library for hashing passwords.
-   **`jsonwebtoken` (JWT):** For secure authentication and authorization.
-   **`cors`:** Middleware for enabling Cross-Origin Resource Sharing.
-   **`dotenv`:** To load environment variables from a `.env` file.

### Frontend (Android)
-   **Kotlin:** Primary programming language for Android development.
-   **Android SDK:** Development kit for Android applications.
-   **Retrofit:** Type-safe HTTP client for Android and Java.
-   **Gson:** Library for converting Java objects to JSON and vice-versa.
-   **OkHttp Logging Interceptor:** For logging HTTP requests and responses (useful for debugging).

## Setup Instructions

Follow these steps to set up and run the project locally.

### 1. Backend Setup

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/your-username/AttendenceManagmentSystem.git
    cd AttendenceManagmentSystem/backend
    ```

2.  **Install dependencies:**
    ```bash
    npm install
    ```

3.  **Environment Variables:**
    Create a `.env` file in the `backend` directory with the following content. Replace placeholders with your actual database connection string and desired port.

    ```env
    PORT=3000
    DATABASE_URL="postgresql://user:password@host:port/database"
    JWT_SECRET="your_jwt_secret_key" # Choose a strong, unique secret key
    ```
    *   **`DATABASE_URL`**: Your PostgreSQL connection string. If you're using a local PostgreSQL, it might look like `postgresql://localhost:5432/attendancedb`.
    *   **`JWT_SECRET`**: A secret key for signing JWT tokens. Make sure this is a strong, random string.

4.  **Initialize the Database:**
    Connect to your PostgreSQL database and run the SQL commands from `init_db.sql` to create tables and populate initial data.

    ```sql
    -- Example commands to run in your PostgreSQL client (e.g., psql)
    CREATE DATABASE attendancedb;
    \c attendancedb;
    -- Then, copy and paste the content of backend/init_db.sql
    ```

5.  **Run the Backend Server:**
    ```bash
    npm start
    ```
    The backend server will start running, typically on `http://localhost:3000` (or the port you specified in `.env`).

### 2. Frontend (Android Application) Setup

1.  **Open in Android Studio:**
    Open the `AttendenceManagmentSystem` project in Android Studio.

2.  **Configure Backend URL:**
    The Android application needs to know where your backend server is running. By default, it's configured in `app/build.gradle.kts`. You might need to change the `BASE_URL` to your backend's IP address or domain if you are not running it on `192.168.0.36`.

    Locate this section in `app/build.gradle.kts`:
    ```kotlin
    buildConfigField(
        "String",
        "BASE_URL",
        "\"http://192.168.0.36:3000/api/\"" // <--- Update this if necessary
    )
    ```
    **Important:** If running the backend locally, use your machine's local IP address (e.g., `http://192.168.1.x:3000/api/`) instead of `localhost` or `127.0.0.1` if you are testing on a physical Android device or a different emulator configuration.

3.  **Build and Run:**
    Sync Gradle, then build and run the application on an Android emulator or a physical device from Android Studio.

## Usage

### For Teachers
1.  **Sign Up/Log In:** Register a new teacher account or log in with existing credentials. (e.g., `sn@gmail.com` with password `pro123` from `init_db.sql`).
2.  **Dashboard:** Access the teacher dashboard to manage classes and students.
3.  **Add/Edit Students:** Add new students to your classes or modify existing student details.
4.  **Take Attendance:** Select a class and mark students as present or absent for a specific date.

### For Students
1.  **Log In:** Log in with your student credentials (e.g., `A01` with password `stu123` for Harry Potter from `init_db.sql`).
2.  **Dashboard:** View your attendance history.

---
**Note:** The Android application uses `usesCleartextTraffic="true"` for development convenience. For production environments, it is highly recommended to use HTTPS.
