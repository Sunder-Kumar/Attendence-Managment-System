package com.example.attendencemanagmentsystem.student.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.student.models.StudentLoginRequest;
import com.example.attendencemanagmentsystem.student.models.StudentLoginResponse;
import com.example.attendencemanagmentsystem.network.ApiClientProvider;
import com.example.attendencemanagmentsystem.student.network.StudentApiService;
import com.example.attendencemanagmentsystem.student.utils.StudentSessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentLoginActivity extends AppCompatActivity {

    private TextInputEditText editTextRollNo, editTextPassword;
    private Button buttonLogin;
    private ProgressBar progressBar;
    private StudentSessionManager sessionManager;
    private StudentApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        sessionManager = new StudentSessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startDashboardActivity();
            return;
        }

        editTextRollNo = findViewById(R.id.editTextRollNo);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        progressBar = findViewById(R.id.progressBar);

        buttonLogin.setOnClickListener(v -> attemptLogin());

        // Initialize API client asynchronously
        setLoading(true); // Show loader, disable button
        ApiClientProvider.getStudentApiClient(this, new ApiClientProvider.ApiClientCallback<StudentApiService>() {
            @Override
            public void onClientInitialized(StudentApiService service) {
                apiService = service;
                setLoading(false); // Hide loader, enable button
            }

            @Override
            public void onInitializationError(Exception e) {
                setLoading(false);
                buttonLogin.setEnabled(false); // Keep button disabled
                Toast.makeText(StudentLoginActivity.this, "Failed to connect to server. Please check network.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String rollNo = editTextRollNo.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (rollNo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both roll number and password", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        StudentLoginRequest loginRequest = new StudentLoginRequest(rollNo, password);
        apiService.loginStudent(loginRequest).enqueue(new Callback<StudentLoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<StudentLoginResponse> call, @NonNull Response<StudentLoginResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.saveSession(response.body().getToken(), response.body().getStudent());
                    Toast.makeText(StudentLoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    startDashboardActivity();
                } else {
                    Toast.makeText(StudentLoginActivity.this, "Login Failed: Invalid credentials", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<StudentLoginResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(StudentLoginActivity.this, "Login Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startDashboardActivity() {
        Intent intent = new Intent(this, StudentDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!isLoading);
    }
}
