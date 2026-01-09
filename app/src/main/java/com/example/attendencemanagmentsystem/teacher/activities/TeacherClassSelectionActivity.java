package com.example.attendencemanagmentsystem.teacher.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.LandingActivity;
import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.adapters.ClassAdapter;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;
import com.example.attendencemanagmentsystem.teacher.utils.TeacherSessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherClassSelectionActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private RecyclerView recyclerViewClasses;
    private TextView textViewNoClasses;
    private Button buttonAddNewClass;

    private ApiService apiService;
    private TeacherSessionManager sessionManager;
    private ClassAdapter classAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_class_selection);

        apiService = ApiClient.getApiService(this);
        sessionManager = new TeacherSessionManager(this);

        toolbar = findViewById(R.id.toolbar);
        recyclerViewClasses = findViewById(R.id.recyclerViewClasses);
        textViewNoClasses = findViewById(R.id.textViewNoClasses);
        buttonAddNewClass = findViewById(R.id.buttonAddNewClass);

        setSupportActionBar(toolbar);
        toolbar.setOnMenuItemClickListener(this::onOptionsItemSelected);

        setupRecyclerView();

        buttonAddNewClass.setOnClickListener(v -> showAddClassDialog());

        fetchClasses();
    }

    private void setupRecyclerView() {
        recyclerViewClasses.setLayoutManager(new LinearLayoutManager(this));
        classAdapter = new ClassAdapter(className -> {
            // On class selected, navigate to TeacherDashboardActivity
            Intent intent = new Intent(TeacherClassSelectionActivity.this, TeacherDashboardActivity.class);
            intent.putExtra("CLASS_NAME", className);
            startActivity(intent);
            finish(); // Finish this activity so teacher can't go back here without re-selecting
        });
        recyclerViewClasses.setAdapter(classAdapter);
    }

    private void fetchClasses() {
        apiService.getClasses().enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(@NonNull Call<List<String>> call, @NonNull Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<String> classes = response.body();
                    if (classes.isEmpty()) {
                        textViewNoClasses.setVisibility(View.VISIBLE);
                        recyclerViewClasses.setVisibility(View.GONE);
                    } else {
                        textViewNoClasses.setVisibility(View.GONE);
                        recyclerViewClasses.setVisibility(View.VISIBLE);
                        classAdapter.setClasses(classes);
                    }
                } else {
                    Toast.makeText(TeacherClassSelectionActivity.this, "Failed to fetch classes.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<String>> call, @NonNull Throwable t) {
                Toast.makeText(TeacherClassSelectionActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddClassDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Class");

        final EditText input = new EditText(this);
        input.setHint("Enter Class Name (e.g., Grade 10 A)");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String newClassName = input.getText().toString().trim();
            if (!newClassName.isEmpty()) {
                // When a new class is added, the teacher is immediately taken to the dashboard for this class
                Intent intent = new Intent(TeacherClassSelectionActivity.this, TeacherDashboardActivity.class);
                intent.putExtra("CLASS_NAME", newClassName);
                startActivity(intent);
                finish(); // Finish this activity
            } else {
                Toast.makeText(TeacherClassSelectionActivity.this, "Class name cannot be empty.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        sessionManager.logoutUser();
        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}