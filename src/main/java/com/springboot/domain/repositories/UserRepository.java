package com.springboot.domain.repositories;

import com.springboot.domain.entities.User;
import java.util.Optional;

/**
 * User repository interface - defines contracts for user data access.
 * 
 * Located in domain layer to follow CLEAN Architecture:
 * - Domain layer defines interfaces (abstractions)
 * - Infrastructure layer implements them (concrete implementations)
 * - This ensures domain doesn't depend on infrastructure
 * 
 * Single Responsibility: User data access only
 * Single Source of Truth: One way to query users
 */
public interface UserRepository {
    
    /**
     * Find user by username.
     * 
     * @param username The username to search for
     * @return Optional containing user if found, empty otherwise
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by ID.
     * 
     * @param id The user ID to search for
     * @return Optional containing user if found, empty otherwise
     */
    Optional<User> findById(Long id);

    /**
     * Check if a user exists by username.
     * 
     * @param username The username to check
     * @return true if user exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Check if a user exists by email.
     * 
     * @param email The email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Save or update a user.
     * 
     * @param user The user to save
     * @return The saved user with generated ID
     */
    User save(User user);
}
