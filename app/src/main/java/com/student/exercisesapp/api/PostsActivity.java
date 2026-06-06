package com.student.exercisesapp.api;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.student.exercisesapp.R;

public class PostsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PostAdapter adapter;
    private ProgressBar progressBar;
    private Button btnLoad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_posts);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("API Posts Viewer");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Connect UI elements
        recyclerView = findViewById(R.id.recyclerViewPosts);
        progressBar = findViewById(R.id.progressBar);
        btnLoad = findViewById(R.id.btnLoadPosts);

        // Set up RecyclerView with empty list initially
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PostAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Load button triggers the API call
        btnLoad.setOnClickListener(v -> fetchPosts());

        // Auto-load when screen opens
        fetchPosts();
    }

    private void fetchPosts() {
        progressBar.setVisibility(View.VISIBLE);
        btnLoad.setEnabled(false);

        // Make the API call using Retrofit
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Post>> call = apiService.getPosts();

        call.enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                progressBar.setVisibility(View.GONE);
                btnLoad.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    List<Post> posts = response.body();
                    adapter.updatePosts(posts);
                    Toast.makeText(PostsActivity.this, "Loaded " + posts.size() + " posts", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PostsActivity.this, "API error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLoad.setEnabled(true);
                Toast.makeText(PostsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
