package com.student.exercisesapp.firebase;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.student.exercisesapp.R;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private Context context;
    private List<Student> studentList;
    private OnDeleteListener deleteListener;

    // Interface so the Activity can handle the delete action
    public interface OnDeleteListener {
        void onDelete(Student student);
    }

    public StudentAdapter(Context context, List<Student> studentList, OnDeleteListener deleteListener) {
        this.context = context;
        this.studentList = studentList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the card layout for each student row
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        // Fill in the card text fields
        holder.tvName.setText(student.getName());
        holder.tvEmail.setText(student.getEmail());
        holder.tvStudentId.setText("ID: " + student.getStudentId());
        holder.tvCourse.setText("Course: " + student.getCourse());

        // Click → open AddEditStudentActivity with this student's data pre-filled
        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditStudentActivity.class);
            intent.putExtra("documentId", student.getId());
            intent.putExtra("name", student.getName());
            intent.putExtra("email", student.getEmail());
            intent.putExtra("studentId", student.getStudentId());
            intent.putExtra("course", student.getCourse());
            context.startActivity(intent);
        });

        // Long press → show confirmation dialog before deleting
        holder.cardView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Student")
                    .setMessage("Delete " + student.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteListener.onDelete(student))
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // Called when search filters the list — replaces the displayed list
    public void updateList(List<Student> newList) {
        this.studentList = newList;
        notifyDataSetChanged();
    }

    // ViewHolder: holds references to the views inside each card
    static class StudentViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvEmail, tvStudentId, tvCourse;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardStudent);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            tvCourse = itemView.findViewById(R.id.tvStudentCourse);
        }
    }
}
