package com.bank.subhan.users.security;

import com.bank.subhan.users.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Provider using JJWT library (version 0.13.0)
 * Generates and validates JWT tokens for authentication
 */
@Slf4j
public class JwtTokenProvider {

    private static final String SECRET_KEY = "bank-microservices-secret-key-for-jwt-token-generation-2026-production-key";
    private static final long EXPIRATION_TIME = 86400000; // 24 hours in milliseconds

    private static final SecretKey key = Keys.hmacShaKeyFor(
            SECRET_KEY.getBytes(StandardCharsets.UTF_8)
    );

    /**
     * Generate JWT token for authenticated user
     */
    public static String generateToken(User user) {
        log.info("Generating JWT token for user: {}", user.getUsername());

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("role", user.getRole());
        claims.put("accountNumber", user.getAccountNumber());

        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + EXPIRATION_TIME);

        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUsername())
                .setIssuedAt(issuedAt)
                .setExpiration(expiresAt)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();

        log.info("JWT token generated successfully for user: {}", user.getUsername());
        return token;
    }

    /**
     * Validate JWT token
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception ex) {
            log.error("JWT token validation failed: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Get username from JWT token
     */
    public static String getUsernameFromToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (Exception ex) {
            log.error("Failed to extract username from token: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Get user ID from JWT token
     */
    public static String getUserIdFromToken(String token) {
        try {
            return (String) Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get("userId");
        } catch (Exception ex) {
            log.error("Failed to extract userId from token: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Get role from JWT token
     */
    public static String getRoleFromToken(String token) {
        try {
            return (String) Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get("role");
        } catch (Exception ex) {
            log.error("Failed to extract role from token: {}", ex.getMessage());
            return null;
        }
    }
}
