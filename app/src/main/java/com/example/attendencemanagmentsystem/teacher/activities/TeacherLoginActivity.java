package com.example.attendencemanagmentsystem.teacher.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.models.LoginRequest;
import com.example.attendencemanagmentsystem.teacher.models.LoginResponse;
import com.example.attendencemanagmentsystem.network.ApiClientProvider;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherLoginActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail, editTextPassword;
    private Button buttonLogin;
    private ProgressBar progressBar;
    private TeacherSessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_login);

        sessionManager = new TeacherSessionManager(this);

        // If user is already logged in, go to class selection immediately
        if (sessionManager.isLoggedIn()) {
            startClassSelectionActivity();
            return; // Skip the rest of the setup
        }

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        progressBar = findViewById(R.id.progressBar);

        buttonLogin.setOnClickListener(v -> attemptLogin());

        // Initialize API client asynchronously
        setLoading(true); // Show loader, disable button
        ApiClientProvider.getTeacherApiClient(this, new ApiClientProvider.ApiClientCallback<ApiService>() {
            @Override
            public void onClientInitialized(ApiService service) {
                apiService = service;
                setLoading(false); // Hide loader, enable button
            }

            @Override
            public void onInitializationError(Exception e) {
                setLoading(false);
                buttonLogin.setEnabled(false); // Keep button disabled on error
                Toast.makeText(TeacherLoginActivity.this, "Failed to connect to server. Please check network.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        LoginRequest loginRequest = new LoginRequest(email, password);
        apiService.loginTeacher(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getToken();
                    sessionManager.saveAuthToken(token);
                    Toast.makeText(TeacherLoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    startClassSelectionActivity();
                } else {
                    Toast.makeText(TeacherLoginActivity.this, "Login Failed: Invalid credentials", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TeacherLoginActivity.this, "Login Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startClassSelectionActivity() {
        Intent intent = new Intent(TeacherLoginActivity.this, TeacherClassSelectionActivity.class);
        startActivity(intent);
        finish(); // Prevent returning to login screen
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            buttonLogin.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            buttonLogin.setEnabled(true);
        }
    }
}