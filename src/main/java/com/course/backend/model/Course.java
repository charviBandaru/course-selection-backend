package com.course.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    private String id;

    private String title;
    private String instructor;
    private String day;
    private String startTime;
    private String endTime;
    private int capacity;

    @ManyToMany(mappedBy = "registeredCourses")
    @JsonIgnore
    private Set<User> registeredUsers = new HashSet<>();

    public Course() {}

    public Course(String id, String title, String instructor, String day, String startTime, String endTime, int capacity) {
        this.id = id;
        this.title = title;
        this.instructor = instructor;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public Set<User> getRegisteredUsers() { return registeredUsers; }
    public void setRegisteredUsers(Set<User> registeredUsers) { this.registeredUsers = registeredUsers; }
}
