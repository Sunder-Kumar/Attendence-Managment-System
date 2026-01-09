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
import com.example.attendencemanagmentsystem.teacher.models.LoginResponse;
import com.example.attendencemanagmentsystem.teacher.models.TeacherRegistrationRequest;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherSignupActivity extends AppCompatActivity {

    private TextInputEditText editTextName, editTextEmail, editTextPassword;
    private Button buttonSignup;
    private ProgressBar progressBar;
    private TeacherSessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_signup);

        sessionManager = new TeacherSessionManager(this);
        apiService = ApiClient.getApiService(this);

        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonSignup = findViewById(R.id.buttonSignup);
        progressBar = findViewById(R.id.progressBar);

        buttonSignup.setOnClickListener(v -> attemptSignup());
    }

    private void attemptSignup() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        TeacherRegistrationRequest registrationRequest = new TeacherRegistrationRequest(name, email, password);
        apiService.registerTeacher(registrationRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getToken();
                    sessionManager.saveAuthToken(token);
                    Toast.makeText(TeacherSignupActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    startClassSelectionActivity(); // Redirect to class selection
                } else {
                    Toast.makeText(TeacherSignupActivity.this, "Registration Failed", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TeacherSignupActivity.this, "Registration Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startClassSelectionActivity() {
        Intent intent = new Intent(this, TeacherClassSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonSignup.setEnabled(!isLoading);
    }
}
