package com.springboot.domain.services;

/**
 * Domain service interface for password hashing.
 * Decouples the domain/application layer from specific framework implementations (like Spring Security BCrypt).
 */
public interface PasswordHasher {
    /**
     * Hash a plain-text password.
     * 
     * @param rawPassword The raw password to hash
     * @return The hashed password
     */
    String hash(String rawPassword);

    /**
     * Verify a plain-text password against a hashed one.
     * 
     * @param rawPassword The plain-text password
     * @param hashedWith Salted and hashed password
     * @return true if they match
     */
    boolean matches(String rawPassword, String hashedWith);
}
