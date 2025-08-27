package com.example.railway.controller;

import com.example.railway.entity.User;
import com.example.railway.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // allow frontend to connect
public class UserController {

    @Autowired
    private UserService userService;

    // -------- Register --------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User savedUser = userService.registerUser(user);

            return ResponseEntity.ok(new ApiResponse(true, "User registered successfully",
                    new UserResponse(savedUser.getId(), savedUser.getName(), savedUser.getEmail())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // -------- Login --------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            User loggedIn = userService.loginUser(user.getEmail(), user.getPassword());

            return ResponseEntity.ok(new ApiResponse(true, "Login successful",
                    new UserResponse(loggedIn.getId(), loggedIn.getName(), loggedIn.getEmail())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid credentials", null));
        }
    }

    // -------- DTO to hide password --------
    static class UserResponse {
        private Long id;
        private String name;
        private String email;

        public UserResponse(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
    }

    // -------- Standard API Response --------
    static class ApiResponse {
        private boolean success;
        private String message;
        private UserResponse user;

        public ApiResponse(boolean success, String message, UserResponse user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public UserResponse getUser() { return user; }
    }
}
