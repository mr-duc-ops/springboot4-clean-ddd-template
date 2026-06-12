package com.springboot.application.usecases.user.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.springboot.application.usecases.user.BlacklistUserUseCase;
import com.springboot.application.usecases.user.dto.BlacklistUserRequest;
import com.springboot.application.usecases.user.dto.BlacklistUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;

/**
 * Implementation of BlacklistUserUseCase
 * 
 * Orchestrates blacklisting a user:
 * 1. Find user by ID
 * 2. Check if already blacklisted
 * 3. Update account status to BLACKLISTED
 * 4. Save changes
 * 5. Return confirmation
 * 
 * This is an atomic operation. Once called, user cannot login.
 * To reverse: would need separate UnblacklistUserUseCase.
 * 
 * Domain-Driven Design:
 * - Separate use case for separate business operation
 * - Can be reused by other workflows
 * - Can be called from admin controllers, scheduled jobs, etc.
 */
@Component
public class BlacklistUserUseCaseImpl implements BlacklistUserUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(BlacklistUserUseCaseImpl.class);
    
    private final UserRepository userRepository;
    
    public BlacklistUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public BlacklistUserResponse blacklist(BlacklistUserRequest request) throws AppException {
        logger.debug("Blacklisting user ID: {} - Reason: {}", request.userId(), request.reason());
        
        // Step 1: Validate user ID
        if (request.userId() == null || request.userId() <= 0) {
            logger.error("Invalid user ID for blacklist: {}", request.userId());
            throw new AppException(
                ErrorCode.VALIDATION_ERROR,
                "User not found"
            );
        }
        
        // Step 2: Find user
        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> {
                logger.warn("Attempted to blacklist non-existent user ID: {}", request.userId());
                return new AppException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "User not found"
                );
            });
        
        // Step 3: Check if already blacklisted
        if (user.isBlacklisted()) {
            logger.warn("User already blacklisted, ID: {} - Username: {}", request.userId(), user.getUsername());
            throw new AppException(
                ErrorCode.AUTH_ACCESS_DENIED,
                "User is already blacklisted"
            );
        }
        
        // Step 4: Update account status using domain transition method (Rich Model behavior)
        user.blacklist();
        
        // Step 5: Save changes
        User savedUser = userRepository.save(user);
        logger.info("User blacklisted successfully: {} (ID: {}) - Reason: {}", 
            savedUser.getUsername(), savedUser.getId(), request.reason());
        
        return new BlacklistUserResponse(
            savedUser.getId(),
            savedUser.getUsername(),
            request.reason()
        );
    }
}
