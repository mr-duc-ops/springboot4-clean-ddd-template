package com.springboot.application.usecases.user.dto;

/**
 * Output DTO for BlacklistUserUseCase
 * 
 * Immutable record containing blacklisted user information.
 */
public record BlacklistUserResponse(
    Long userId,
    String username,
    String reason
) {
}
