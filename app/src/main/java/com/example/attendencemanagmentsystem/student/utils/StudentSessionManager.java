package com.example.attendencemanagmentsystem.student.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.attendencemanagmentsystem.student.models.Student;
import com.google.gson.Gson;

public class StudentSessionManager {

    private static final String PREF_NAME = "StudentSession";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_STUDENT_DETAILS = "student_details";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public StudentSessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    /**
     * Stores the authentication token and student details.
     * @param token The JWT from the backend.
     * @param student The logged-in student's details.
     */
    public void saveSession(String token, Student student) {
        String studentJson = gson.toJson(student);
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.putString(KEY_STUDENT_DETAILS, studentJson);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Fetches the stored authentication token.
     * @return The stored JWT, or null if it doesn't exist.
     */
    public String fetchAuthToken() {
        return pref.getString(KEY_AUTH_TOKEN, null);
    }

    /**
     * Fetches the logged-in student's details.
     * @return The Student object, or null if not logged in.
     */
    public Student getStudentDetails() {
        String studentJson = pref.getString(KEY_STUDENT_DETAILS, null);
        if (studentJson != null) {
            return gson.fromJson(studentJson, Student.class);
        }
        return null;
    }

    /**
     * Checks if the user is currently logged in.
     * @return true if logged in, false otherwise.
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Clears the session data, effectively logging the user out.
     */
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
}