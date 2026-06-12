package com.springboot.application.usecases.auth.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.springboot.application.usecases.auth.GenerateAuthTokenUseCase;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenRequest;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.configurations.security.JwtProvider;

/**
 * Implementation of GenerateAuthTokenUseCase
 * 
 * Orchestrates JWT token generation:
 * 1. Validate user ID is present
 * 2. Generate JWT token via JwtProvider
 * 3. Return token to caller
 * 
 * This is an atomic operation for token generation.
 * Can be used independently for token refresh scenarios.
 */
@Component
public class GenerateAuthTokenUseCaseImpl implements GenerateAuthTokenUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(GenerateAuthTokenUseCaseImpl.class);
    
    private final JwtProvider jwtProvider;
    
    public GenerateAuthTokenUseCaseImpl(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }
    
    @Override
    public GenerateAuthTokenResponse generate(GenerateAuthTokenRequest request) throws AppException {
        logger.debug("Generating authentication token for user ID: {}", request.userId());
        
        // Validate user ID
        if (request.userId() == null || request.userId() <= 0) {
            logger.error("Invalid user ID for token generation: {}", request.userId());
            throw new AppException(
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Cannot generate token without valid user ID"
            );
        }
        
        try {
            // Generate JWT token
            String token = jwtProvider.generateToken(request.userId().toString());
            logger.info("Authentication token generated successfully for user ID: {}", request.userId());
            return new GenerateAuthTokenResponse(token);
        } catch (Exception e) {
            logger.error("Failed to generate authentication token for user ID: {}", request.userId(), e);
            throw new AppException(
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Failed to generate authentication token"
            );
        }
    }
}
