package com.springboot.application.usecases.auth;

import com.springboot.application.usecases.auth.dto.GenerateAuthTokenRequest;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenResponse;
import com.springboot.configurations.exceptions.AppException;

/**
 * Use Case: Generate Authentication Token
 * 
 * Responsibility: Generate a JWT token for an authenticated user.
 * This is an atomic operation that creates the authentication token.
 * 
 * Business Rules:
 * - Token must be cryptographically secure
 * - Token must have expiration time
 * - Token must contain user identity
 * 
 * Returns: JWT token string
 * Throws: AppException if token generation fails
 */
public interface GenerateAuthTokenUseCase {
    
    /**
     * Generates authentication token for user
     * 
     * @param request Contains user ID for token generation
     * @return Response containing JWT token
     * @throws AppException if token generation fails
     */
    GenerateAuthTokenResponse generate(GenerateAuthTokenRequest request) throws AppException;
}
