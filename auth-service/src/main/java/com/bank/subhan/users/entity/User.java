package com.bank.subhan.users.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {

    @Id
    private String userId = java.util.UUID.randomUUID().toString();
    
    @Column(unique = true)
    private String username;
    
    private String password;
    
    @Column(nullable = false)
    private String role = "USER"; // Default role USER
    
    @Column(unique = true, nullable = false, updatable = false)
    private String accountNumber;
    
    private boolean enabled = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
