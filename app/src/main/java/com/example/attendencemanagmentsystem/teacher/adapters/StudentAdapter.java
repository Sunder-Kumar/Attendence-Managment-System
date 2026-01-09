package com.example.attendencemanagmentsystem.teacher.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.models.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList = new ArrayList<>();
    private List<Student> studentListFull; // To store the full list for filtering
    private final OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onEditClick(Student student);
        void onDeleteClick(Student student);
    }

    public StudentAdapter(OnStudentClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student, listener);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void setStudents(List<Student> students) {
        this.studentListFull = new ArrayList<>(students); // Copy the full list
        this.studentList = students;
        notifyDataSetChanged();
    }

    public void filterList(String text) {
        studentList.clear();
        if (text.isEmpty()) {
            studentList.addAll(studentListFull);
        } else {
            text = text.toLowerCase();
            for (Student student : studentListFull) {
                if (student.getName().toLowerCase().contains(text) ||
                    student.getRollNo().toLowerCase().contains(text)) {
                    studentList.add(student);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final TextView textViewDetails;
        private final Button buttonEdit;
        private final Button buttonDelete;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewStudentName);
            textViewDetails = itemView.findViewById(R.id.textViewStudentDetails);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }

        public void bind(final Student student, final OnStudentClickListener listener) {
            textViewName.setText(student.getName());
            String details = "Roll No: " + student.getRollNo() + " | Class: " + student.getClassName();
            textViewDetails.setText(details);

            buttonEdit.setOnClickListener(v -> listener.onEditClick(student));
            buttonDelete.setOnClickListener(v -> listener.onDeleteClick(student));
        }
    }
}
