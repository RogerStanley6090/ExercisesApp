package com.student.exercisesapp.firebase;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import com.student.exercisesapp.R;

public class AddEditStudentActivity extends AppCompatActivity {

    private EditText etName, etEmail, etStudentId, etCourse;
    private Button btnSave;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private String documentId; // null if adding, non-null if editing
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        db = FirebaseFirestore.getInstance();

        // Connect UI elements
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etStudentId = findViewById(R.id.etStudentId);
        etCourse = findViewById(R.id.etCourse);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        // Check if we received existing student data (edit mode)
        documentId = getIntent().getStringExtra("documentId");
        if (documentId != null) {
            // EDIT MODE — pre-fill fields with existing data
            isEditMode = true;
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Student");

            etName.setText(getIntent().getStringExtra("name"));
            etEmail.setText(getIntent().getStringExtra("email"));
            etStudentId.setText(getIntent().getStringExtra("studentId"));
            etCourse.setText(getIntent().getStringExtra("course"));
        } else {
            // ADD MODE
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add Student");
        }

        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void saveStudent() {
        // Get values from input fields
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String course = etCourse.getText().toString().trim();

        // Validate — don't allow empty fields
        if (TextUtils.isEmpty(name)) { etName.setError("Name is required"); return; }
        if (TextUtils.isEmpty(email)) { etEmail.setError("Email is required"); return; }
        if (TextUtils.isEmpty(studentId)) { etStudentId.setError("Student ID is required"); return; }
        if (TextUtils.isEmpty(course)) { etCourse.setError("Course is required"); return; }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        // Build a map of the data to save in Firestore
        Map<String, Object> studentData = new HashMap<>();
        studentData.put("name", name);
        studentData.put("email", email);
        studentData.put("studentId", studentId);
        studentData.put("course", course);

        if (isEditMode) {
            // UPDATE existing document
            db.collection("students")
                    .document(documentId)
                    .update(studentData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Student updated!", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to list
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // ADD new document (Firestore generates the ID automatically)
            db.collection("students")
                    .add(studentData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Student added!", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to list
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
