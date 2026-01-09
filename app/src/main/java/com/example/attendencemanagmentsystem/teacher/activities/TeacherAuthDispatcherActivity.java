package com.example.attendencemanagmentsystem.teacher.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;

public class TeacherAuthDispatcherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TeacherSessionManager sessionManager = new TeacherSessionManager(this);
        if (sessionManager.isLoggedIn()) {
            // If already logged in, redirect to class selection
            Intent intent = new Intent(this, TeacherClassSelectionActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_teacher_auth_dispatcher);

        Button goToSignupButton = findViewById(R.id.buttonGoToTeacherSignup);
        Button goToLoginButton = findViewById(R.id.buttonGoToTeacherLogin);

        goToSignupButton.setOnClickListener(v -> {
            startActivity(new Intent(this, TeacherSignupActivity.class));
        });

        goToLoginButton.setOnClickListener(v -> {
            startActivity(new Intent(this, TeacherLoginActivity.class));
        });
    }
}
