package com.example.attendencemanagmentsystem.student.models;

import com.google.gson.annotations.SerializedName;

public class Attendance {

    @SerializedName("id")
    private int id;

    @SerializedName("date")
    private String date;

    @SerializedName("status")
    private String status;

    // Getters
    public int getId() {
        return id;
    }

    public String getDate() {
        // You might want to format this date string further in the UI
        return date;
    }

    public String getStatus() {
        return status;
    }
}
