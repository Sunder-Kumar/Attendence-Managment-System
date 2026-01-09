package com.example.attendencemanagmentsystem.student.models;

import com.google.gson.annotations.SerializedName;

public class StudentLoginResponse {

    @SerializedName("token")
    private String token;

    @SerializedName("student")
    private Student student;

    // Getters
    public String getToken() {
        return token;
    }

    public Student getStudent() {
        return student;
    }
}
