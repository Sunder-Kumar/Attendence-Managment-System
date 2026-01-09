package com.example.attendencemanagmentsystem.student.models;

import com.google.gson.annotations.SerializedName;

public class StudentLoginRequest {
    @SerializedName("roll_no")
    private String rollNo;

    @SerializedName("password")
    private String password;

    public StudentLoginRequest(String rollNo, String password) {
        this.rollNo = rollNo;
        this.password = password;
    }

    // Getters
    public String getRollNo() {
        return rollNo;
    }

    public String getPassword() {
        return password;
    }
}
