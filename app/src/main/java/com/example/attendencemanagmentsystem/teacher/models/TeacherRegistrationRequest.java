package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

public class TeacherRegistrationRequest {

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    public TeacherRegistrationRequest(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
}
