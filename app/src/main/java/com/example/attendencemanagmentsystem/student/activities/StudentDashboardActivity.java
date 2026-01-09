package com.example.attendencemanagmentsystem.student.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.MainActivity; // Added this import
import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.LandingActivity;
import com.example.attendencemanagmentsystem.student.adapters.StudentAttendanceAdapter;
import com.example.attendencemanagmentsystem.student.models.Attendance;
import com.example.attendencemanagmentsystem.student.models.Student;
import com.example.attendencemanagmentsystem.student.network.StudentApiClient;
import com.example.attendencemanagmentsystem.student.network.StudentApiService;
import com.example.attendencemanagmentsystem.student.utils.StudentSessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentDashboardActivity extends AppCompatActivity {

    private TextView textViewStudentName, textViewStudentDetails, textViewAttendancePercentage, textViewEmpty;
    private RecyclerView recyclerViewAttendance;
    private StudentAttendanceAdapter attendanceAdapter;
    private ProgressBar progressBar;
    private MaterialToolbar toolbar;

    private StudentSessionManager sessionManager;
    private StudentApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        sessionManager = new StudentSessionManager(this);
        apiService = StudentApiClient.getApiService(this);

        // Find views
        toolbar = findViewById(R.id.toolbar);
        textViewStudentName = findViewById(R.id.textViewStudentName);
        textViewStudentDetails = findViewById(R.id.textViewStudentDetails);
        textViewAttendancePercentage = findViewById(R.id.textViewAttendancePercentage);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        recyclerViewAttendance = findViewById(R.id.recyclerViewAttendanceHistory);
        progressBar = findViewById(R.id.progressBar);

        setupToolbar();
        setupRecyclerView();
        populateStudentInfo();
        fetchAttendanceHistory();
    }

    private void setupToolbar() {
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                logout();
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        recyclerViewAttendance.setLayoutManager(new LinearLayoutManager(this));
        attendanceAdapter = new StudentAttendanceAdapter();
        recyclerViewAttendance.setAdapter(attendanceAdapter);
    }

    private void populateStudentInfo() {
        Student student = sessionManager.getStudentDetails();
        if (student != null) {
            textViewStudentName.setText(student.getName());
            String details = "Roll No: " + student.getRollNo() + " | Class: " + student.getClassName();
            textViewStudentDetails.setText(details);
        }
    }

    private void fetchAttendanceHistory() {
        Student student = sessionManager.getStudentDetails();
        if (student == null) {
            Toast.makeText(this, "Error: Student not logged in.", Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        setLoading(true);
        apiService.getAttendance(student.getId()).enqueue(new Callback<List<Attendance>>() {
            @Override
            public void onResponse(@NonNull Call<List<Attendance>> call, @NonNull Response<List<Attendance>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<Attendance> attendanceList = response.body();
                    if (attendanceList.isEmpty()) {
                        textViewEmpty.setVisibility(View.VISIBLE);
                        recyclerViewAttendance.setVisibility(View.GONE);
                        textViewAttendancePercentage.setText("N/A");
                    } else {
                        textViewEmpty.setVisibility(View.GONE);
                        recyclerViewAttendance.setVisibility(View.VISIBLE);
                        attendanceAdapter.setAttendanceList(attendanceList);
                        calculateAndDisplayPercentage(attendanceList);
                    }
                } else {
                    Toast.makeText(StudentDashboardActivity.this, "Failed to load attendance history.", Toast.LENGTH_SHORT).show();
                    textViewEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Attendance>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(StudentDashboardActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                textViewEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void calculateAndDisplayPercentage(List<Attendance> attendanceList) {
        if (attendanceList == null || attendanceList.isEmpty()) {
            textViewAttendancePercentage.setText("N/A");
            return;
        }

        long presentCount = 0;
        for (Attendance record : attendanceList) {
            if ("Present".equalsIgnoreCase(record.getStatus())) {
                presentCount++;
            }
        }

        double percentage = ((double) presentCount / attendanceList.size()) * 100;
        textViewAttendancePercentage.setText(String.format(Locale.getDefault(), "%.1f%%", percentage));
    }


    private void logout() {
        sessionManager.logoutUser();
        // After logging out, we need a way to get back to a login selection screen.
        // We will modify MainActivity for this.
        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }
}
