package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Student implements Serializable {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("roll_no")
    private String rollNo;

    @SerializedName("class_name")
    private String className;

    // A field for the frontend to manage state, e.g., in an attendance list.
    // The @Expose annotation from Gson can prevent this from being serialized
    // during API calls if needed, but for now, we will manage it manually.
    private transient String attendanceStatus = "Present"; // Default status

    public Student(String name, String rollNo, String className) {
        this.name = name;
        this.rollNo = rollNo;
        this.className = className;
    }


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

    public String getClassName() {
        return className;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    // Setters
    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }
}
