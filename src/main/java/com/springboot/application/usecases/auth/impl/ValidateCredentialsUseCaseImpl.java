package com.springboot.application.usecases.auth.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.springboot.application.usecases.auth.ValidateCredentialsUseCase;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsRequest;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;
import com.springboot.domain.services.PasswordHasher;

@Component
public class ValidateCredentialsUseCaseImpl implements ValidateCredentialsUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ValidateCredentialsUseCaseImpl.class);
    
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    
    public ValidateCredentialsUseCaseImpl(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }
    
    @Override
    public ValidateCredentialsResponse validate(ValidateCredentialsRequest request) throws AppException {
        logger.debug("Validating credentials for username: {}", request.username());
        
        // Step 1: Find user by username
        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> {
                logger.warn("Login attempt with non-existent username: {}", request.username());
                return new AppException(
                    ErrorCode.AUTH_INVALID_CREDENTIALS,
                    "Invalid username or password"
                );
            });
        
        // Step 2: Check if user is blacklisted
        if (user.isBlacklisted()) {
            logger.warn("Login attempt by blacklisted user: {}", request.username());
            throw new AppException(
                ErrorCode.AUTH_ACCESS_DENIED,
                "Your account has been blacklisted"
            );
        }
        
        // Step 3: Verify password via Domain Service
        if (!user.verifyPassword(request.password(), passwordHasher)) {
            logger.warn("Login attempt with invalid password for username: {}", request.username());
            throw new AppException(
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Invalid username or password"
            );
        }
        
        // Step 4: Check if account is active
        if (!user.isLoginEnabled()) {
            logger.warn("Login attempt for disabled/suspended account: {}", request.username());
            throw new AppException(
                ErrorCode.AUTH_ACCESS_DENIED,
                "Account is disabled or suspended"
            );
        }
        
        logger.info("Credentials validated successfully for username: {}", request.username());
        return ValidateCredentialsResponse.from(user);
    }
}
