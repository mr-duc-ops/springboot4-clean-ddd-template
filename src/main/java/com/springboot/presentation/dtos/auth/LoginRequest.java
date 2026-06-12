package com.springboot.presentation.dtos.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Login request body.
 * 
 * Fields:
 * - username: User's registered username (required, 3-100 chars)
 * - password: Plain text password (required, 8-255 chars, will be verified against BCrypt hash)
 * 
 * Validation:
 * - All fields are required (@NotBlank)
 * - username: 3-100 characters
 * - password: 8-255 characters (enforces minimum strength)
 * 
 * Response:
 * - JWT token in HttpOnly cookie (not in response body)
 * - userId and username in response body
 */
@Schema(description = "User login request")
public record LoginRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        @Schema(description = "Registered username", example = "user_name")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        @Schema(description = "Plain text password", example = "SecurePass123!")
        String password
) {
}