package com.springboot.application.usecases.auth.dto;

/**
 * Input DTO for ValidateCredentialsUseCase
 * 
 * Immutable record containing the credentials to validate.
 */
public record ValidateCredentialsRequest(
    String username,
    String password
) {
}
