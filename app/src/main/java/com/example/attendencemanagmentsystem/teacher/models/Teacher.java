package com.example.attendencemanagmentsystem.teacher.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Teacher implements Serializable {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
