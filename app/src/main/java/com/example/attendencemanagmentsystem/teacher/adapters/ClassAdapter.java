package com.example.attendencemanagmentsystem.teacher.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendencemanagmentsystem.R;

import java.util.ArrayList;
import java.util.List;

public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {

    private List<String> classes = new ArrayList<>();
    private OnClassSelectedListener listener;

    public interface OnClassSelectedListener {
        void onClassSelected(String className);
    }

    public ClassAdapter(OnClassSelectedListener listener) {
        this.listener = listener;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        String className = classes.get(position);
        holder.textViewClassName.setText(className);
        holder.buttonSelectClass.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClassSelected(className);
            }
        });
    }

    @Override
    public int getItemCount() {
        return classes.size();
    }

    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView textViewClassName;
        Button buttonSelectClass;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewClassName = itemView.findViewById(R.id.textViewClassName);
            buttonSelectClass = itemView.findViewById(R.id.buttonSelectClass);
        }
    }
}