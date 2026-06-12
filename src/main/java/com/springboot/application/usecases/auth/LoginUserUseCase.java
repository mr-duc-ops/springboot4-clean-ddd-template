package com.springboot.application.usecases.auth;

import com.springboot.application.usecases.auth.dto.LoginUserRequest;
import com.springboot.application.usecases.auth.dto.LoginUserResponse;
import com.springboot.configurations.exceptions.AppException;

/**
 * Use Case: Login User
 * 
 * Responsibility: Orchestrate the complete login flow for a user.
 * This is the main orchestration use case that composes other atomic use cases.
 * 
 * Flow:
 * 1. Validate credentials (ValidateCredentialsUseCase)
 * 2. Generate authentication token (GenerateAuthTokenUseCase)
 * 3. Return authenticated user with token
 * 
 * Business Rules:
 * - User must have valid credentials
 * - User must be active
 * - Authentication token must be generated
 * 
 * Returns: User ID, username, and authentication token
 * Throws: AppException if any step fails
 */
public interface LoginUserUseCase {
    
    /**
     * Executes login flow for user
     * 
     * @param request Contains username and password
     * @return Response with user info and authentication token
     * @throws AppException if login fails at any step
     */
    LoginUserResponse login(LoginUserRequest request) throws AppException;
}
