package com.example.attendencemanagmentsystem.teacher.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class TeacherSessionManager {

    private static final String PREF_NAME = "TeacherSession";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Context context;

    public TeacherSessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Stores the authentication token in SharedPreferences.
     * @param token The JWT received from the backend.
     */
    public void saveAuthToken(String token) {
        editor.putString(KEY_AUTH_TOKEN, token);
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