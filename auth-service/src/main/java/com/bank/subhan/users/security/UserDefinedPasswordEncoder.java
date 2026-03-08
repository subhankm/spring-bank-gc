package com.bank.subhan.users.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Custom Password Encoder using Base64 encoding with salt
 * For production, use more secure algorithms like bcrypt, scrypt, or argon2
 */
public class UserDefinedPasswordEncoder {

    private static final String SALT = "bank-app-security-salt-2026";

    /**
     * Encode password with salt using Base64
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        String saltedPassword = rawPassword + SALT;
        return Base64.getEncoder().encodeToString(saltedPassword.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Verify if raw password matches encoded password
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        String encodedRawPassword = encode(rawPassword);
        return encodedRawPassword.equals(encodedPassword);
    }
}
