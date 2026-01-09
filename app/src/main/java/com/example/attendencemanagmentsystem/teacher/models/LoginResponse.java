package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("teacher")
    private Teacher teacher;

    // Getters
    public String getToken() {
        return token;
    }

    public Teacher getTeacher() {
        return teacher;
    }
}
