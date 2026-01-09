package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TakeAttendanceRequest {

    @SerializedName("attendance")
    private List<AttendanceRecord> attendance;

    @SerializedName("class_name")
    private String className;

    public TakeAttendanceRequest(List<AttendanceRecord> attendance, String className) {
        this.attendance = attendance;
        this.className = className;
    }

    // Getters
    public List<AttendanceRecord> getAttendance() {
        return attendance;
    }

    public String getClassName() {
        return className;
    }
}
