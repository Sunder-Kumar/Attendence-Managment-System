package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

public class StudentAttendanceStatus {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("roll_no")
    private String rollNo;

    @SerializedName("status")
    private String status;

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getStatus() {
        return status;
    }
}
