package com.springboot.application.usecases.auth;

import com.springboot.application.usecases.auth.dto.ValidateCredentialsRequest;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsResponse;
import com.springboot.configurations.exceptions.AppException;

/**
 * Use Case: Validate User Credentials
 * 
 * Responsibility: Verify that provided username and password match a valid user account.
 * This is an atomic operation that can be reused by other use cases.
 * 
 * Business Rules:
 * - Username must exist in the system
 * - Password must match the stored hash
 * - Account must be active
 * 
 * Returns: User entity if validation passes
 * Throws: AppException if username not found or password incorrect
 */
public interface ValidateCredentialsUseCase {
    
    /**
     * Validates user credentials (username and password)
     * 
     * @param request Contains username and password to validate
     * @return Response with validated user information
     * @throws AppException if credentials are invalid
     */
    ValidateCredentialsResponse validate(ValidateCredentialsRequest request) throws AppException;
}
