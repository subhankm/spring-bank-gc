package com.bank.subhan.users.controller;

import com.bank.subhan.users.dto.LoginRequest;
import com.bank.subhan.users.dto.LoginResponse;
import com.bank.subhan.users.dto.RegisterRequest;
import com.bank.subhan.users.dto.UserResponse;
import com.bank.subhan.users.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/bank")
public class UserController {

    @Autowired
    private UserService userService;
    @GetMapping("/api/hi")
    public ResponseEntity<String> getUser() {
            String response = "Hello from User Service!";
            log.info("Hi endpoint called, responding with: {}", response);
        return ResponseEntity.ok(response);
    }
    /**
     * POST /auth/bank/api/register - Register new user
     */
    @PostMapping("/api/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Register endpoint called for username: {}", request.getUsername());
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /auth/bank/api/login - Login user
     */
    @PostMapping("/api/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login endpoint called for username: {}", request.getUsername());
        LoginResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /auth/bank/api/user/{userId} - Get user by ID
     */
    @GetMapping("/api/user/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String userId) {
        log.info("Get user endpoint called for userId: {}", userId);
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /auth/bank/internal/delete/{userId} - Delete user (internal call)
     */
    @PostMapping("/internal/delete/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable String userId) {
        log.info("Delete user endpoint called for userId: {}", userId);
        userService.deleteUser(userId);
        return ResponseEntity.ok("User deleted successfully");
    }
}
