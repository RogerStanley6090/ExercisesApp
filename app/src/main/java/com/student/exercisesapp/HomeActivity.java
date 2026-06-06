package com.student.exercisesapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import com.student.exercisesapp.api.PostsActivity;
import com.student.exercisesapp.firebase.StudentListActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Button to open Firebase Student Manager (Part A)
        Button btnFirebase = findViewById(R.id.btnFirebaseDemo);
        btnFirebase.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, StudentListActivity.class);
            startActivity(intent);
        });

        // Button to open API Posts Viewer (Part B)
        Button btnApi = findViewById(R.id.btnApiDemo);
        btnApi.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, PostsActivity.class);
            startActivity(intent);
        });
    }
}