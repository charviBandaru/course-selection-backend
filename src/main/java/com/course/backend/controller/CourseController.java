package com.course.backend.controller;

import com.course.backend.model.Course;
import com.course.backend.model.User;
import com.course.backend.repository.CourseRepository;
import com.course.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @PostMapping
    public Course addOrUpdateCourse(@RequestBody Course course) {
        return courseRepository.save(course);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable String id) {
        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Course course = courseRepository.findById(id).get();
        for (User u : course.getRegisteredUsers()) {
            u.getRegisteredCourses().remove(course);
            userRepository.save(u);
        }
        courseRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/registrations")
    public Map<String, List<String>> getAllRegistrations() {
        Map<String, List<String>> registrations = new HashMap<>();
        List<User> users = userRepository.findAll();
        for (User user : users) {
             List<String> courseIds = user.getRegisteredCourses().stream()
                     .map(Course::getId)
                     .collect(Collectors.toList());
             registrations.put(user.getId(), courseIds);
        }
        return registrations;
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<?> registerForCourse(@PathVariable String id, @RequestParam String userId) {
        Optional<Course> courseOpt = courseRepository.findById(id);
        Optional<User> userOpt = userRepository.findById(userId);

        if (!courseOpt.isPresent() || !userOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Course or User not found.");
        }

        Course course = courseOpt.get();
        User user = userOpt.get();

        if (user.getRegisteredCourses().contains(course)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("You are already registered for this course.");
        }

        // Capacity check
        int currentEnrollment = course.getRegisteredUsers().size();
        if (currentEnrollment >= course.getCapacity()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("This course is full.");
        }

        // Time conflict check
        for (Course c : user.getRegisteredCourses()) {
            if (c.getDay().equals(course.getDay())) {
                int startA = timeToMinutes(course.getStartTime());
                int endA = timeToMinutes(course.getEndTime());
                int startB = timeToMinutes(c.getStartTime());
                int endB = timeToMinutes(c.getEndTime());
                if (startA < endB && endA > startB) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("This course conflicts with your existing schedule.");
                }
            }
        }

        user.getRegisteredCourses().add(course);
        userRepository.save(user);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/drop")
    public ResponseEntity<?> dropCourse(@PathVariable String id, @RequestParam String userId) {
        Optional<Course> courseOpt = courseRepository.findById(id);
        Optional<User> userOpt = userRepository.findById(userId);

        if (courseOpt.isPresent() && userOpt.isPresent()) {
            User user = userOpt.get();
            Course course = courseOpt.get();
            user.getRegisteredCourses().remove(course);
            userRepository.save(user);
        }
        return ResponseEntity.ok().build();
    }

    private int timeToMinutes(String t) {
        String[] parts = t.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}
