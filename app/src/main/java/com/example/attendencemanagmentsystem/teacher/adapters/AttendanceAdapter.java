package com.example.attendencemanagmentsystem.teacher.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.teacher.models.Student;
import java.util.ArrayList;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private List<Student> studentList = new ArrayList<>();

    public AttendanceAdapter() {}

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void setStudents(List<Student> students) {
        this.studentList = students;
        notifyDataSetChanged();
    }

    public List<Student> getStudentList() {
        return studentList;
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final TextView textViewRollNo;
        private final RadioGroup radioGroupStatus;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewStudentName);
            textViewRollNo = itemView.findViewById(R.id.textViewStudentRollNo);
            radioGroupStatus = itemView.findViewById(R.id.radioGroupStatus);
        }

        public void bind(final Student student) {
            textViewName.setText(student.getName());
            textViewRollNo.setText("Roll No: " + student.getRollNo());

            // Set the radio button state based on the student's status
            if ("Present".equals(student.getAttendanceStatus())) {
                radioGroupStatus.check(R.id.radioButtonPresent);
            } else {
                radioGroupStatus.check(R.id.radioButtonAbsent);
            }

            // Update the student's status when a radio button is clicked
            radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.radioButtonPresent) {
                    student.setAttendanceStatus("Present");
                } else if (checkedId == R.id.radioButtonAbsent) {
                    student.setAttendanceStatus("Absent");
                }
            });
        }
    }
}
