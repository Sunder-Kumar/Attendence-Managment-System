package com.example.attendencemanagmentsystem;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.student.activities.StudentDashboardActivity;
import com.example.attendencemanagmentsystem.student.utils.StudentSessionManager;
import com.example.attendencemanagmentsystem.teacher.activities.TeacherDashboardActivity;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;

/**
 * MainActivity now acts as a master dispatcher.
 * It checks if a teacher or student is logged in and routes them to the
 * appropriate dashboard. If no one is logged in, it goes to a landing page
 * where the user can select their role.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Session managers for both user types
        TeacherSessionManager teacherSessionManager = new TeacherSessionManager(this);
        StudentSessionManager studentSessionManager = new StudentSessionManager(this);

        // Check sessions and navigate accordingly
        if (teacherSessionManager.isLoggedIn()) {
            startActivity(new Intent(this, TeacherDashboardActivity.class));
        } else if (studentSessionManager.isLoggedIn()) {
            startActivity(new Intent(this, StudentDashboardActivity.class));
        } else {
            // No one is logged in, show the role selection screen
            startActivity(new Intent(this, LandingActivity.class));
        }

        finish(); // Finish this activity
    }
}