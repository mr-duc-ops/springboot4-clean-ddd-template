package com.springboot.application.usecases.auth.dto;

/**
 * Output DTO for LoginUserUseCase
 * 
 * Immutable record containing authenticated user information.
 * Includes user identity and authentication token.
 */
public record LoginUserResponse(
    Long userId,
    String username,
    String token
) {
}
