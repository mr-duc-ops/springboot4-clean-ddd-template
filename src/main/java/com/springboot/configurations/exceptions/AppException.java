package com.springboot.configurations.exceptions;

import lombok.Getter;

/**
 * Custom application exception for domain/business logic errors.
 * 
 * Design:
 * - Wraps ErrorCode enum to provide semantic errors
 * - Carries both error code and user-facing message
 * - Allows exception handlers to map to HTTP responses
 * 
 * Usage:
 *   throw new AppException(ErrorCode.AUTH_INVALID_CREDENTIALS, "Username or password incorrect");
 * 
 * Handler will catch this and return 401 Unauthorized with error details.
 */
@Getter
public class AppException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final String message;

    public AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.message = message;
    }

    public AppException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.message = message;
    }
}
