package com.course.backend.config;

import com.course.backend.model.Course;
import com.course.backend.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public void run(String... args) throws Exception {
        if (courseRepository.count() == 0) {
            courseRepository.saveAll(Arrays.asList(
                new Course("CS101", "Introduction to Computer Science", "Dr. Smith", "Mon", "09:00", "10:30", 40),
                new Course("CS201", "Data Structures", "Prof. Johnson", "Mon", "10:30", "12:00", 35),
                new Course("MA101", "Calculus I", "Dr. Lee", "Tue", "09:00", "10:30", 50),
                new Course("PH101", "Physics I", "Dr. Brown", "Wed", "11:00", "12:30", 45)
            ));
        }
    }
}
