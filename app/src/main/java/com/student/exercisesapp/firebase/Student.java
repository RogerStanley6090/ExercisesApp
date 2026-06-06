package com.student.exercisesapp.firebase;

public class Student {

    private String id;       // Firestore document ID (not stored in Firestore, set locally)
    private String name;     // Attribute 1
    private String email;    // Attribute 2
    private String studentId; // Attribute 3
    private String course;   // Attribute 4

    // Empty constructor REQUIRED by Firestore to deserialize documents
    public Student() { }

    public Student(String name, String email, String studentId, String course) {
        this.name = name;
        this.email = email;
        this.studentId = studentId;
        this.course = course;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
}