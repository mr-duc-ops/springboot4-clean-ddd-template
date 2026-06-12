package com.springboot.application.usecases.auth.dto;

import com.springboot.domain.entities.User;

/**
 * Output DTO for ValidateCredentialsUseCase
 * 
 * Immutable record containing validated user information.
 * Returned when credentials are valid.
 */
public record ValidateCredentialsResponse(
    Long userId,
    String username
) {
    /**
     * Factory method to create response from User entity
     * 
     * @param user Validated user entity
     * @return Response with user information
     */
    public static ValidateCredentialsResponse from(User user) {
        return new ValidateCredentialsResponse(user.getId(), user.getUsername());
    }
}
