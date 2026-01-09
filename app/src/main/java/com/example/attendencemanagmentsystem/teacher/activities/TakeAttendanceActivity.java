package com.example.attendencemanagmentsystem.teacher.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.adapters.AttendanceAdapter;
import com.example.attendencemanagmentsystem.teacher.models.AttendanceRecord;
import com.example.attendencemanagmentsystem.teacher.models.Student;
import com.example.attendencemanagmentsystem.teacher.models.StudentAttendanceStatus;
import com.example.attendencemanagmentsystem.teacher.models.TakeAttendanceRequest;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TakeAttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AttendanceAdapter takeAttendanceAdapter; // For today's attendance
    private ApiService apiService;
    private ProgressBar progressBar;
    private TextView textViewSelectedDate, textViewEmpty;
    private Button buttonChangeDate, buttonSubmitAttendance;
    private MaterialToolbar toolbar;

    private String selectedDate;
    private SimpleDateFormat sdf;
    private String selectedClassName; // To hold the class name from TeacherDashboard

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        apiService = ApiClient.getApiService(this);

        selectedClassName = getIntent().getStringExtra("CLASS_NAME");
        if (selectedClassName == null || selectedClassName.isEmpty()) {
            Toast.makeText(this, "Error: Class name not provided.", Toast.LENGTH_LONG).show();
            finish(); // Close activity if no class is selected
            return;
        }

        // Find views
        toolbar = findViewById(R.id.toolbar);
        progressBar = findViewById(R.id.progressBar);
        textViewSelectedDate = findViewById(R.id.textViewSelectedDate);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        recyclerView = findViewById(R.id.recyclerViewPastAttendance); // Corrected ID
        buttonChangeDate = findViewById(R.id.buttonChangeDate);
        buttonSubmitAttendance = findViewById(R.id.buttonSubmitAttendance);

        toolbar.setNavigationOnClickListener(v -> finish());
        buttonChangeDate.setOnClickListener(v -> showDatePickerDialog());
        buttonSubmitAttendance.setOnClickListener(v -> submitAttendance());

        sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        setupRecyclerView();

        // Set initial date to today and fetch attendance
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        updateDateAndFetch(year, month, day);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        takeAttendanceAdapter = new AttendanceAdapter();
        recyclerView.setAdapter(takeAttendanceAdapter);
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        // Parse selectedDate if it's already set to initialize the DatePicker with it
        if (selectedDate != null && !selectedDate.isEmpty()) {
            try {
                Date date = sdf.parse(selectedDate);
                c.setTime(date);
                year = c.get(Calendar.YEAR);
                month = c.get(Calendar.MONTH);
                day = c.get(Calendar.DAY_OF_MONTH);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, monthOfYear, dayOfMonth) -> updateDateAndFetch(year1, monthOfYear, dayOfMonth),
                year, month, day);
        datePickerDialog.show();
    }
    
    private void updateDateAndFetch(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, dayOfMonth);
        selectedDate = sdf.format(calendar.getTime());
        textViewSelectedDate.setText("Date: " + selectedDate);

        fetchStudentsAndAttendance();
    }

    // Fetches students and their attendance for the selected date
    private void fetchStudentsAndAttendance() {
        setLoading(true);
        apiService.getStudents(selectedClassName).enqueue(new Callback<List<Student>>() {
            @Override
            public void onResponse(@NonNull Call<List<Student>> call, @NonNull Response<List<Student>> studentsResponse) {
                if (!studentsResponse.isSuccessful() || studentsResponse.body() == null) {
                    setLoading(false);
                    Toast.makeText(TakeAttendanceActivity.this, "Failed to load students.", Toast.LENGTH_SHORT).show();
                    textViewEmpty.setText("Failed to load students.");
                    textViewEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                List<Student> fetchedStudents = studentsResponse.body();
                if (fetchedStudents.isEmpty()) {
                    setLoading(false);
                    textViewEmpty.setText("No students assigned to you in this class.");
                    textViewEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                apiService.getAttendanceByDate(selectedDate, selectedClassName).enqueue(new Callback<List<StudentAttendanceStatus>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<StudentAttendanceStatus>> call, @NonNull Response<List<StudentAttendanceStatus>> attendanceResponse) {
                        setLoading(false);
                        List<StudentAttendanceStatus> existingAttendance = attendanceResponse.body() != null ? attendanceResponse.body() : new ArrayList<>();
                        
                        java.util.Map<Integer, String> attendanceMap = new java.util.HashMap<>();
                        for (StudentAttendanceStatus record : existingAttendance) {
                            attendanceMap.put(record.getId(), record.getStatus());
                        }

                        for (Student student : fetchedStudents) {
                            String status = attendanceMap.get(student.getId());
                            if (status != null) {
                                student.setAttendanceStatus(status);
                            } else {
                                student.setAttendanceStatus("Present"); // Default status if not marked
                            }
                        }

                        recyclerView.setVisibility(View.VISIBLE);
                        takeAttendanceAdapter.setStudents(fetchedStudents);
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<StudentAttendanceStatus>> call, @NonNull Throwable t) {
                        setLoading(false);
                        Toast.makeText(TakeAttendanceActivity.this, "Error fetching existing attendance: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        for (Student student : fetchedStudents) {
                            student.setAttendanceStatus("Present");
                        }
                        recyclerView.setVisibility(View.VISIBLE);
                        takeAttendanceAdapter.setStudents(fetchedStudents);
                    }
                });
            }

            @Override
            public void onFailure(@NonNull Call<List<Student>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TakeAttendanceActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                textViewEmpty.setText("An error occurred loading students.");
                textViewEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void submitAttendance() {
        List<Student> students = takeAttendanceAdapter.getStudentList();
        if (students.isEmpty()) {
            Toast.makeText(this, "No students to submit attendance for.", Toast.LENGTH_SHORT).show();
            return;
        }

        List<AttendanceRecord> records = new ArrayList<>();
        for (Student student : students) {
            records.add(new AttendanceRecord(student.getId(), selectedDate, student.getAttendanceStatus()));
        }

        TakeAttendanceRequest request = new TakeAttendanceRequest(records, selectedClassName);
        setLoading(true);

        apiService.postAttendance(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(TakeAttendanceActivity.this, "Attendance submitted successfully!", Toast.LENGTH_SHORT).show();
                    // After successful submission, refresh the view for today
                    updateDateAndFetch(
                        Calendar.getInstance().get(Calendar.YEAR),
                        Calendar.getInstance().get(Calendar.MONTH),
                        Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                    );
                } else {
                    Toast.makeText(TakeAttendanceActivity.this, "Failed to submit attendance.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TakeAttendanceActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonSubmitAttendance.setEnabled(!isLoading);
    }
}
