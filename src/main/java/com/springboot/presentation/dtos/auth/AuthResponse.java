
package com.springboot.presentation.dtos.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Auth response body (both register and login).
 * 
 * Contains:
 * - userId: Database ID for subsequent API calls
 * - username: User's login username
 * - token: JWT authentication token (not serialized in JSON, used for cookie)
 * 
 * Does NOT include in JSON response:
 * - password: Never returned
 * - token: Marked with @JsonIgnore, token is placed in HttpOnly cookie instead
 * 
 * Design:
 * - Internal use: AuthService returns token internally
 * - Controller extracts token from response and sets HttpOnly cookie
 * - JSON response omits token for security (avoid exposing in browser history)
 * 
 * Usage:
 * - /api/auth/register → returns {userId, username} after account creation
 * - /api/auth/login → returns {userId, username} after successful authentication
 *   (token automatically in HttpOnly cookie)
 */
@Schema(description = "Authentication response (register and login)")
public record AuthResponse(
        @Schema(description = "User's unique identifier", example = "1")
        Long userId,

        @Schema(description = "User's login username", example = "user_name")
        String username,
        
        @JsonIgnore
        @Schema(hidden = true)
        String token
) {
    /**
     * Constructor for when token is not needed (e.g., register flow)
     */
    public AuthResponse(Long userId, String username) {
        this(userId, username, null);
    }
}
