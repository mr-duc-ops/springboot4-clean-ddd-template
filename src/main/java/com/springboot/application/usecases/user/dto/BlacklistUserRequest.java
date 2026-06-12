package com.springboot.application.usecases.user.dto;

/**
 * Input DTO for BlacklistUserUseCase
 * 
 * Immutable record containing user to blacklist and reason.
 */
public record BlacklistUserRequest(
    Long userId,
    String reason
) {
}
