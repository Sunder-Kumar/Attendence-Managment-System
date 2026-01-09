package com.example.attendencemanagmentsystem.teacher.activities;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.models.Student;
import com.example.attendencemanagmentsystem.teacher.models.StudentRequest;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditStudentActivity extends AppCompatActivity {

    private TextInputEditText editTextName, editTextRollNo, editTextClassName, editTextPassword;
    private TextInputLayout layoutPassword;
    private Button buttonSave;
    private ProgressBar progressBar;
    private TextView textViewTitle;
    private MaterialToolbar toolbar;

    private ApiService apiService;
    private boolean isEditMode = false;
    private Student existingStudent;
    private String selectedClassName; // To hold the class name from TeacherDashboard

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        apiService = ApiClient.getApiService(this);

        // Get class name from intent
        selectedClassName = getIntent().getStringExtra("CLASS_NAME");
        if (selectedClassName == null) {
            Toast.makeText(this, "Error: Class name not provided.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Find views
        toolbar = findViewById(R.id.toolbar);
        textViewTitle = findViewById(R.id.textViewTitle);
        editTextName = findViewById(R.id.editTextStudentName);
        editTextRollNo = findViewById(R.id.editTextRollNo);
        editTextClassName = findViewById(R.id.editTextClassName);
        editTextPassword = findViewById(R.id.editTextPassword);
        layoutPassword = findViewById(R.id.layoutPassword);
        buttonSave = findViewById(R.id.buttonSave);
        progressBar = findViewById(R.id.progressBar);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Check if it's edit mode
        if (getIntent().hasExtra("STUDENT_DATA")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                existingStudent = getIntent().getSerializableExtra("STUDENT_DATA", Student.class);
            } else {
                // For older Android versions
                existingStudent = (Student) getIntent().getSerializableExtra("STUDENT_DATA");
            }
            isEditMode = true;
        }

        setupUI();

        buttonSave.setOnClickListener(v -> saveStudent());
    }

    private void setupUI() {
        if (isEditMode) {
            textViewTitle.setText("Edit Student");
            buttonSave.setText("Update Student");
            editTextName.setText(existingStudent.getName());
            editTextRollNo.setText(existingStudent.getRollNo());
            editTextClassName.setText(existingStudent.getClassName());
            editTextClassName.setEnabled(false); // Class name cannot be changed in edit mode
            // Password field is hidden and optional for updates
            layoutPassword.setVisibility(View.GONE);
        } else {
            textViewTitle.setText("Add Student");
            buttonSave.setText("Save Student");
            editTextClassName.setText(selectedClassName); // Pre-fill class name for new student
            editTextClassName.setEnabled(false); // Class name is fixed based on selection
            layoutPassword.setVisibility(View.VISIBLE);
        }
    }

    private void saveStudent() {
        String name = editTextName.getText().toString().trim();
        String rollNo = editTextRollNo.getText().toString().trim();
        // Use selectedClassName, not from editTextClassName as it might be disabled
        String className = selectedClassName; 
        String password = editTextPassword.getText().toString().trim();

        if (name.isEmpty() || rollNo.isEmpty() || className.isEmpty()) {
            Toast.makeText(this, "Name, Roll No, and Class are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isEditMode && password.isEmpty()) {
            Toast.makeText(this, "Password is required for new students.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        if (isEditMode) {
            // In our setup, update does not include password.
            // Pass the selectedClassName to the update API call
            StudentRequest studentRequest = new StudentRequest(name, rollNo, className);
            apiService.updateStudent(existingStudent.getId(), studentRequest).enqueue(getStudentCallback("updated"));
        } else {
            // Pass the selectedClassName to the create API call
            StudentRequest studentRequest = new StudentRequest(name, rollNo, className, password);
            apiService.createStudent(studentRequest).enqueue(getStudentCallback("created"));
        }
    }

    private Callback<Student> getStudentCallback(String action) {
        return new Callback<Student>() {
            @Override
            public void onResponse(@NonNull Call<Student> call, @NonNull Response<Student> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(AddEditStudentActivity.this, "Student " + action + " successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to the dashboard
                } else {
                    Toast.makeText(AddEditStudentActivity.this, "Failed to " + action + " student.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Student> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(AddEditStudentActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonSave.setEnabled(!isLoading);
    }
}
