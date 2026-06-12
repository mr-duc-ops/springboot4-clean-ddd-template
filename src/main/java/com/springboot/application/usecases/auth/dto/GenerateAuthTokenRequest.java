package com.springboot.application.usecases.auth.dto;

/**
 * Input DTO for GenerateAuthTokenUseCase
 * 
 * Immutable record containing user ID for token generation.
 */
public record GenerateAuthTokenRequest(
    Long userId
) {
}
