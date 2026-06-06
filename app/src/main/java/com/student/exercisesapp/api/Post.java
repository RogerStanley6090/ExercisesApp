package com.student.exercisesapp.api;

public class Post {
    private int id;
    private int userId;
    private String title;
    private String body;

    // Empty constructor
    public Post() { }

    // Getters (Gson uses these to map JSON fields to Java fields)
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
}
