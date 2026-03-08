package com.bank.subhan.users.service;

import com.bank.subhan.users.dto.LoginRequest;
import com.bank.subhan.users.dto.LoginResponse;
import com.bank.subhan.users.dto.RegisterRequest;
import com.bank.subhan.users.dto.UserResponse;
import com.bank.subhan.users.entity.User;
import com.bank.subhan.users.exception.InvalidCredentialsException;
import com.bank.subhan.users.exception.UserAlreadyExistsException;
import com.bank.subhan.users.exception.UserNotFoundException;
import com.bank.subhan.users.repository.UserRepository;
import com.bank.subhan.users.security.JwtTokenProvider;
import com.bank.subhan.users.security.UserDefinedPasswordEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Register a new user
     */
    public UserResponse register(RegisterRequest request) {
        log.info("Registering new user with username: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("User already exists with username: {}", request.getUsername());
            throw new UserAlreadyExistsException("Username already exists");
        }

        if (userRepository.existsByAccountNumber(request.getAccountNumber())) {
            log.warn("User already exists with account number: {}", request.getAccountNumber());
            throw new UserAlreadyExistsException("Account number already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(UserDefinedPasswordEncoder.encode(request.getPassword()));
        user.setAccountNumber(request.getAccountNumber());
        user.setRole("USER");
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with userId: {}", savedUser.getUserId());

        return UserResponse.builder()
                .userId(savedUser.getUserId())
                .username(savedUser.getUsername())
                .accountNumber(savedUser.getAccountNumber())
                .role(savedUser.getRole())
                .enabled(savedUser.isEnabled())
                .message("User registered successfully")
                .build();
    }

    /**
     * Login user with username and password
     * Generates JWT token on successful login
     */
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for username: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!UserDefinedPasswordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user: {}", request.getUsername());
            throw new InvalidCredentialsException("Invalid credentials");
        }

        if (!user.isEnabled()) {
            log.warn("User is disabled: {}", request.getUsername());
            throw new InvalidCredentialsException("User account is disabled");
        }

        // Generate JWT token
        String jwtToken = JwtTokenProvider.generateToken(user);

        log.info("User logged in successfully: {}", request.getUsername());

        return LoginResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .accountNumber(user.getAccountNumber())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .token(jwtToken)
                .message("Login successful")
                .build();
    }

    /**
     * Get user by userId
     */
    public UserResponse getUserById(String userId) {
        log.info("Fetching user with userId: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .accountNumber(user.getAccountNumber())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .build();
    }

    /**
     * Delete user by userId (internal call)
     */
    public void deleteUser(String userId) {
        log.info("Deleting user with userId: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userRepository.delete(user);
        log.info("User deleted successfully: {}", userId);
    }

    /**
     * Verify if user exists
     */
    public boolean userExists(String userId) {
        return userRepository.existsById(userId);
    }
}
