package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

public class AttendanceRecord {
    @SerializedName("student_id")
    private int studentId;

    @SerializedName("date")
    private String date;

    @SerializedName("status")
    private String status;

    public AttendanceRecord(int studentId, String date, String status) {
        this.studentId = studentId;
        this.date = date;
        this.status = status;
    }

    // Getters
    public int getStudentId() {
        return studentId;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }
}
