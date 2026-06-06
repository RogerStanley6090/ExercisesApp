package com.student.exercisesapp.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com/";
    private static Retrofit instance;

    // Returns the singleton Retrofit instance (creates it on first call)
    public static Retrofit getInstance() {
        if (instance == null) {
            instance = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // Automatically converts JSON to Java objects
                    .build();
        }
        return instance;
    }

    // Convenience method to get the ApiService interface
    public static ApiService getApiService() {
        return getInstance().create(ApiService.class);
    }
}
