package com.example.attendencemanagmentsystem.student.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.R;
import com.example.attendencemanagmentsystem.student.models.Attendance;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentAttendanceAdapter extends RecyclerView.Adapter<StudentAttendanceAdapter.AttendanceViewHolder> {

    private List<Attendance> attendanceList = new ArrayList<>();

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);
        holder.bind(attendance);
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public void setAttendanceList(List<Attendance> attendanceList) {
        this.attendanceList = attendanceList;
        notifyDataSetChanged();
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewDate;
        private final TextView textViewStatus;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
        }

        public void bind(Attendance attendance) {
            // Format date for better readability
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            try {
                Date date = inputFormat.parse(attendance.getDate());
                textViewDate.setText(outputFormat.format(date));
            } catch (ParseException e) {
                textViewDate.setText(attendance.getDate()); // Fallback to raw date
            }
            
            textViewStatus.setText(attendance.getStatus());

            // Set status color
            if ("Present".equalsIgnoreCase(attendance.getStatus())) {
                textViewStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.present_text));
                textViewStatus.setBackground(ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_status_present));
            } else {
                textViewStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.absent_text));
                textViewStatus.setBackground(ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_status_absent));
            }
        }
    }
}
