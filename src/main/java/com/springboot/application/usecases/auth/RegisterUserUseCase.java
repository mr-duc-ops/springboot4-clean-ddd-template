package com.springboot.application.usecases.auth;

import com.springboot.application.usecases.auth.dto.RegisterUserRequest;
import com.springboot.application.usecases.auth.dto.RegisterUserResponse;

/**
 * Use case for registering a new user.
 * 
 * Responsibilities:
 * - Validate if username or email is already taken
 * - Hash password
 * - Create and save new user entity
 * - Return created user information
 */
public interface RegisterUserUseCase {
    RegisterUserResponse register(RegisterUserRequest request);
}
