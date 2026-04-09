package com.course.backend.controller;

import com.course.backend.model.User;
import com.course.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        user.setId(user.getEmail().toLowerCase());
        user.setEmail(user.getEmail().toLowerCase());
        if (userRepository.existsById(user.getId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A user with this email already exists.");
        }
        userRepository.save(user);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        Optional<User> optionalUser = userRepository.findById(loginRequest.getEmail().toLowerCase());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.getPassword().equals(loginRequest.getPassword())) {
                if (loginRequest.getRole() != null && !user.getRole().equals(loginRequest.getRole())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("This account is registered as " + user.getRole() + ". Please select " + user.getRole() + ".");
                }
                return ResponseEntity.ok(user);
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password.");
    }
}
