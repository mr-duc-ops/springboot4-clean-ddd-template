package com.springboot.application.usecases.auth.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.springboot.application.usecases.auth.GenerateAuthTokenUseCase;
import com.springboot.application.usecases.auth.LoginUserUseCase;
import com.springboot.application.usecases.auth.ValidateCredentialsUseCase;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenRequest;
import com.springboot.application.usecases.auth.dto.LoginUserRequest;
import com.springboot.application.usecases.auth.dto.LoginUserResponse;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsRequest;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsResponse;
import com.springboot.configurations.exceptions.AppException;

/**
 * Implementation of LoginUserUseCase
 * 
 * Orchestrates the complete login flow by composing multiple atomic use cases:
 * 1. ValidateCredentialsUseCase - verify username and password
 * 2. GenerateAuthTokenUseCase - create JWT token
 * 
 * This is the primary use case orchestrator. If in the future we need:
 * - Approve login (manual review)
 * - Cancel login (admin intervention)
 * - Create separate use cases for those operations
 * 
 * This demonstrates how Clean Architecture scales: new features become new use cases,
 * existing use cases remain stable and reusable.
 */
@Component
public class LoginUserUseCaseImpl implements LoginUserUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginUserUseCaseImpl.class);
    
    private final ValidateCredentialsUseCase validateCredentialsUseCase;
    private final GenerateAuthTokenUseCase generateAuthTokenUseCase;
    
    public LoginUserUseCaseImpl(
        ValidateCredentialsUseCase validateCredentialsUseCase,
        GenerateAuthTokenUseCase generateAuthTokenUseCase
    ) {
        this.validateCredentialsUseCase = validateCredentialsUseCase;
        this.generateAuthTokenUseCase = generateAuthTokenUseCase;
    }
    
    @Override
    public LoginUserResponse login(LoginUserRequest request) throws AppException {
        logger.debug("Executing login use case for username: {}", request.username());
        
        try {
            // Step 1: Validate credentials (atomic operation)
            logger.debug("Step 1: Validating credentials for username: {}", request.username());
            ValidateCredentialsRequest validateRequest = new ValidateCredentialsRequest(
                request.username(),
                request.password()
            );
            ValidateCredentialsResponse validatedUser = validateCredentialsUseCase.validate(validateRequest);
            logger.debug("Step 1 complete: Credentials validated for user ID: {}", validatedUser.userId());
            
            // Step 2: Generate authentication token (atomic operation)
            logger.debug("Step 2: Generating authentication token for user ID: {}", validatedUser.userId());
            GenerateAuthTokenRequest tokenRequest = new GenerateAuthTokenRequest(validatedUser.userId());
            var tokenResponse = generateAuthTokenUseCase.generate(tokenRequest);
            logger.debug("Step 2 complete: Token generated for user ID: {}", validatedUser.userId());
            
            // Step 3: Compose final response
            LoginUserResponse response = new LoginUserResponse(
                validatedUser.userId(),
                validatedUser.username(),
                tokenResponse.token()
            );
            logger.info("User logged in successfully: {} (ID: {})", request.username(), validatedUser.userId());
            
            return response;
            
        } catch (AppException e) {
            logger.warn("Login failed for username: {} - {}", request.username(), e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error during login for username: {}", request.username(), e);
            throw new AppException(
                com.springboot.configurations.exceptions.ErrorCode.AUTH_INVALID_CREDENTIALS,
                "An unexpected error occurred during login"
            );
        }
    }
}
