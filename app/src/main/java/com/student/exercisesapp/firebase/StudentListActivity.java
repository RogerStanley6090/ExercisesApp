package com.student.exercisesapp.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import com.student.exercisesapp.R;

public class StudentListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private ProgressBar progressBar;
    private EditText etSearch;
    private FloatingActionButton fabAdd;

    private FirebaseFirestore db;
    private List<Student> allStudents = new ArrayList<>();  // Full list from Firestore
    private List<Student> filteredStudents = new ArrayList<>(); // Shown in RecyclerView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        // Set the title in the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Student Manager");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get reference to Firestore database
        db = FirebaseFirestore.getInstance();

        // Connect UI elements to variables
        recyclerView = findViewById(R.id.recyclerViewStudents);
        progressBar = findViewById(R.id.progressBar);
        etSearch = findViewById(R.id.etSearch);
        fabAdd = findViewById(R.id.fabAddStudent);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(this, filteredStudents, student -> deleteStudent(student));
        recyclerView.setAdapter(adapter);

        // FAB: opens AddEditStudentActivity in "add" mode
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(StudentListActivity.this, AddEditStudentActivity.class);
            startActivity(intent);
        });

        // Search: filter the list as the user types
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload students every time we come back (e.g., after adding/editing)
        loadStudents();
    }

    // Load all students from Firestore
    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("students")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allStudents.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Student student = doc.toObject(Student.class);
                        student.setId(doc.getId()); // Store Firestore document ID
                        allStudents.add(student);
                    }
                    // Apply current search filter to the freshly loaded list
                    filterStudents(etSearch.getText().toString());
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load students: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Filter the list based on search text (case-insensitive name match)
    private void filterStudents(String query) {
        filteredStudents.clear();
        if (query.isEmpty()) {
            filteredStudents.addAll(allStudents);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Student s : allStudents) {
                if (s.getName().toLowerCase().contains(lowerQuery)
                        || s.getStudentId().toLowerCase().contains(lowerQuery)) {
                    filteredStudents.add(s);
                }
            }
        }
        adapter.updateList(filteredStudents);
    }

    // Delete a student from Firestore
    private void deleteStudent(Student student) {
        db.collection("students")
                .document(student.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, student.getName() + " deleted", Toast.LENGTH_SHORT).show();
                    loadStudents(); // Refresh the list
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}