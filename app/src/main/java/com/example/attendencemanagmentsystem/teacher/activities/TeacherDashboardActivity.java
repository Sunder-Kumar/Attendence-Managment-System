package com.example.attendencemanagmentsystem.teacher.activities;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Bundle;
import android.content.Intent; // Add this import

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.LandingActivity;
import com.example.attendencemanagmentsystem.teacher.adapters.StudentAdapter;
import com.example.attendencemanagmentsystem.teacher.models.Student;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList; // Correctly placed import
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewStudents;
    private StudentAdapter studentAdapter;
    private ApiService apiService;
    private TeacherSessionManager sessionManager;
    private ProgressBar progressBar;
    private TextView textViewEmpty;
    private MaterialToolbar toolbar;
    private FloatingActionButton fabAddStudent;

    private List<Student> allStudents = new ArrayList<>(); // Store all students for filtering
    private String selectedClassName;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        apiService = ApiClient.getApiService(this);
        sessionManager = new TeacherSessionManager(this);

        selectedClassName = getIntent().getStringExtra("CLASS_NAME");
        if (selectedClassName == null || selectedClassName.isEmpty()) {
            Toast.makeText(this, "Error: No class selected.", Toast.LENGTH_LONG).show();
            finish(); // Close activity if no class is selected
            return;
        }

        toolbar = findViewById(R.id.toolbar);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        fabAddStudent = findViewById(R.id.fabAddStudent);

        setSupportActionBar(toolbar); // Set the toolbar as the ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Students in " + selectedClassName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        setupRecyclerView();

        fabAddStudent.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditStudentActivity.class);
            intent.putExtra("CLASS_NAME", selectedClassName); // Pass class name
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchStudents();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.teacher_dashboard_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Search by name or roll no...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                studentAdapter.filterList(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                studentAdapter.filterList(newText);
                return false;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_take_attendance) {
            Intent intent = new Intent(this, TakeAttendanceActivity.class);
            intent.putExtra("CLASS_NAME", selectedClassName); // Pass class name
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupRecyclerView() {
        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(this));
        studentAdapter = new StudentAdapter(new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onEditClick(Student student) {
                Intent intent = new Intent(TeacherDashboardActivity.this, AddEditStudentActivity.class);
                intent.putExtra("STUDENT_DATA", student);
                intent.putExtra("CLASS_NAME", selectedClassName); // Pass class name
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Student student) {
                showDeleteConfirmationDialog(student);
            }
        });
        recyclerViewStudents.setAdapter(studentAdapter);
    }

    private void fetchStudents() {
        setLoading(true);
        apiService.getStudents(selectedClassName).enqueue(new Callback<List<Student>>() {
            @Override
            public void onResponse(@NonNull Call<List<Student>> call, @NonNull Response<List<Student>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    allStudents = new ArrayList<>(response.body()); // Store the full list
                    studentAdapter.setStudents(allStudents);
                    if (allStudents.isEmpty()) {
                        textViewEmpty.setVisibility(View.VISIBLE);
                        recyclerViewStudents.setVisibility(View.GONE);
                    } else {
                        textViewEmpty.setVisibility(View.GONE);
                        recyclerViewStudents.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(TeacherDashboardActivity.this, "Failed to fetch students.", Toast.LENGTH_SHORT).show();
                    textViewEmpty.setText("Failed to load data.");
                    textViewEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Student>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TeacherDashboardActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                textViewEmpty.setText("An error occurred.");
                textViewEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showDeleteConfirmationDialog(Student student) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteStudent(student))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteStudent(Student student) {
        setLoading(true);
        apiService.deleteStudent(student.getId(), selectedClassName).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(TeacherDashboardActivity.this, "Student deleted successfully.", Toast.LENGTH_SHORT).show();
                    fetchStudents(); // Refresh the list
                } else {
                    Toast.makeText(TeacherDashboardActivity.this, "Failed to delete student.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(TeacherDashboardActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        sessionManager.logoutUser();
        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }
}
