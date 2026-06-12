package com.springboot.application.usecases.auth.dto;

/**
 * Output DTO for GenerateAuthTokenUseCase
 * 
 * Immutable record containing generated JWT token.
 */
public record GenerateAuthTokenResponse(
    String token
) {
}
