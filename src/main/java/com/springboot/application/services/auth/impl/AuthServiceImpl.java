package com.springboot.application.services.auth.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.springboot.application.services.auth.AuthService;
import com.springboot.application.usecases.auth.LoginUserUseCase;
import com.springboot.application.usecases.auth.RegisterUserUseCase;
import com.springboot.application.usecases.auth.dto.LoginUserRequest;
import com.springboot.application.usecases.auth.dto.LoginUserResponse;
import com.springboot.application.usecases.auth.dto.RegisterUserRequest;
import com.springboot.application.usecases.auth.dto.RegisterUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.presentation.dtos.auth.AuthResponse;
import com.springboot.presentation.dtos.auth.LoginRequest;
import com.springboot.presentation.dtos.auth.RegisterRequest;

/**
 * Application Service - Authentication Facade
 * 
 * Role: Bridge between Presentation Layer and Use Cases (Application Layer)
 * 
 * Responsibilities:
 * - Receive HTTP-specific DTOs from Presentation Layer (LoginRequest)
 * - Delegate to use cases in Application Layer
 * - Convert use case responses to HTTP-specific DTOs (AuthResponse)
 * - Handle cross-cutting concerns (logging, monitoring)
 * 
 * Design Principles:
 * - Acts as a facade/adapter pattern
 * - No business logic (all logic is in use cases)
 * - HTTP concerns isolated from business logic
 * - Easy to test with mocked use cases
 * 
 * CLEAN Architecture:
 * - Located in Application Layer (Services package)
 * - Depends on Application Layer (Use Cases)
 * - Depends on Presentation Layer DTOs
 * - Orchestrates use cases, not implements business logic
 */
@Service
public class AuthServiceImpl implements AuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    
    private final LoginUserUseCase loginUserUseCase;
    private final RegisterUserUseCase registerUserUseCase;
    
    public AuthServiceImpl(LoginUserUseCase loginUserUseCase, RegisterUserUseCase registerUserUseCase) {
        this.loginUserUseCase = loginUserUseCase;
        this.registerUserUseCase = registerUserUseCase;
    }
    
    /**
     * Authenticates user and returns user info with token
     * 
     * Flow:
     * 1. Receive LoginRequest (HTTP DTO with username/password)
     * 2. Convert to LoginUserRequest (Use Case DTO)
     * 3. Delegate to LoginUserUseCase
     * 4. Convert LoginUserResponse to AuthResponse (HTTP DTO)
     * 5. Return to caller
     * 
     * All business logic is in LoginUserUseCase:
     * - Credential validation
     * - Token generation
     * - Account status checks
     * 
     * @param request HTTP DTO with username and password
     * @return HTTP DTO with user ID and username (token included but marked @JsonIgnore)
     * @throws AppException if any step fails
     */
    @Override
    public AuthResponse login(LoginRequest request) throws AppException {
        logger.debug("AuthService: Processing login request for username: {}", request.username());
        
        try {
            // Convert HTTP DTO to Use Case DTO
            LoginUserRequest useCaseRequest = new LoginUserRequest(
                request.username(),
                request.password()
            );
            
            // Delegate to use case (business logic is here)
            logger.debug("AuthService: Delegating to LoginUserUseCase");
            LoginUserResponse useCaseResponse = loginUserUseCase.login(useCaseRequest);
            
            // Convert Use Case DTO back to HTTP DTO (including token)
            AuthResponse httpResponse = new AuthResponse(
                useCaseResponse.userId(),
                useCaseResponse.username(),
                useCaseResponse.token()
            );
            
            logger.info("AuthService: Login successful for username: {}", request.username());
            return httpResponse;
            
        } catch (AppException e) {
            logger.warn("AuthService: Login failed for username: {} - {}", request.username(), e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("AuthService: Unexpected error during login for username: {}", request.username(), e);
            throw e;
        }
    }

    /**
     * Registers user and returns user info without token
     * 
     * Flow:
     * 1. Receive RegisterRequest (HTTP DTO with username/password/email)
     * 2. Convert to RegisterUserRequest (Use Case DTO)
     * 3. Delegate to RegisterUserUseCase
     * 4. Convert RegisterUserResponse to AuthResponse (HTTP DTO)
     * 5. Return to caller
     * 
     * All business logic is in RegisterUserUseCase:
     * - Credential validation
     * - Account status checks
     * 
     * @param request HTTP DTO with username and password
     * @return HTTP DTO with user ID and username (no token included)
     * @throws AppException if any step fails
     */
    @Override
    public AuthResponse register(RegisterRequest request) throws AppException {
        logger.debug("AuthService: Processing register request for username: {}", request.username());
        
        try {
            // Convert HTTP DTO to Use Case DTO
            RegisterUserRequest useCaseRequest = new RegisterUserRequest(
                request.username(),
                request.password(),
                request.email(),
                request.ip(),
                request.userAgent()
            );
            
            // Delegate to use case
            logger.debug("AuthService: Delegating to RegisterUserUseCase");
            RegisterUserResponse useCaseResponse = registerUserUseCase.register(useCaseRequest);
            
            // Convert Use Case DTO back to HTTP DTO (no token for registration)
            AuthResponse httpResponse = new AuthResponse(
                useCaseResponse.userId(),
                useCaseResponse.username(),
                null
            );
            
            logger.info("AuthService: Registration successful for username: {}", request.username());
            return httpResponse;
            
        } catch (AppException e) {
            logger.warn("AuthService: Registration failed for username: {} - {}", request.username(), e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("AuthService: Unexpected error during registration for username: {}", request.username(), e);
            throw e;
        }
    }
}
