package com.springboot.application.usecases.auth.dto;

/**
 * Input DTO for LoginUserUseCase
 * 
 * Immutable record containing login credentials.
 */
public record LoginUserRequest(
    String username,
    String password
) {
}
