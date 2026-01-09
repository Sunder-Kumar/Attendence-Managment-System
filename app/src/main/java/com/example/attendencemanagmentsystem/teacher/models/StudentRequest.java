package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

public class StudentRequest {
    @SerializedName("name")
    private String name;

    @SerializedName("roll_no")
    private String rollNo;

    @SerializedName("class_name")
    private String className;

    @SerializedName("password")
    private String password;

    public StudentRequest(String name, String rollNo, String className, String password) {
        this.name = name;
        this.rollNo = rollNo;
        this.className = className;
        this.password = password;
    }

     public StudentRequest(String name, String rollNo, String className) {
        this.name = name;
        this.rollNo = rollNo;
        this.className = className;
        this.password = null; // Password is not always required (e.g., for updates without password change)
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getClassName() {
        return className;
    }

    public String getPassword() {
        return password;
    }
}
