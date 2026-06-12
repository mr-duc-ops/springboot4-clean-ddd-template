package com.springboot.application.services.auth;

import com.springboot.presentation.dtos.auth.AuthResponse;
import com.springboot.presentation.dtos.auth.LoginRequest;
import com.springboot.presentation.dtos.auth.RegisterRequest;
import com.springboot.configurations.exceptions.AppException;

/**
 * Application Service for Authentication Operations
 * 
 * Role: Adapter between Presentation Layer (HTTP) and Application Layer (Use Cases)
 * 
 * This service acts as a facade that:
 * 1. Receives HTTP-specific DTOs (LoginRequest)
 * 2. Delegates to use cases in application layer
 * 3. Returns HTTP-specific DTOs (AuthResponse)
 * 
 * The actual business logic is in use cases (ValidateCredentialsUseCase, GenerateAuthTokenUseCase)
 * This keeps HTTP concerns separated from business logic.
 */
public interface AuthService {
    
    /**
     * Authenticates user with provided credentials.
     * 
     * Delegates to LoginUserUseCase which orchestrates:
     * - Credential validation
     * - Token generation
     * 
     * @param request Login request with username and password
     * @return Authentication response with user info and token
     * @throws AppException if authentication fails at any step
     */
    AuthResponse login(LoginRequest request) throws AppException;

    /**
     * Registers a new user.
     * 
     * Delegates to RegisterUserUseCase which handles:
     * - Checking if username/email exists
     * - Password hashing
     * - Saving to database
     * 
     * @param request Registration request containing username, password, email
     * @return Authentication response without token
     * @throws AppException if username or email is taken
     */
    AuthResponse register(RegisterRequest request) throws AppException;
}