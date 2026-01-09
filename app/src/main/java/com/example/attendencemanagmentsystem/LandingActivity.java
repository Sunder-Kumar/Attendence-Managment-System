package com.example.attendencemanagmentsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.student.activities.StudentLoginActivity;
import com.example.attendencemanagmentsystem.teacher.activities.TeacherAuthDispatcherActivity;

public class LandingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        Button goToTeacherLogin = findViewById(R.id.buttonGoToTeacherLogin);
        Button goToStudentLogin = findViewById(R.id.buttonGoToStudentLogin);

        goToTeacherLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, TeacherAuthDispatcherActivity.class));
        });

        goToStudentLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentLoginActivity.class));
        });
    }
}
