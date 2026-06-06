package com.student.exercisesapp.api;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    // GET request to /posts — returns a list of Post objects
    @GET("posts")
    Call<List<Post>> getPosts();
}
