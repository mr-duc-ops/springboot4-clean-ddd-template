package com.springboot.application.usecases.user;

import com.springboot.application.usecases.user.dto.BlacklistUserRequest;
import com.springboot.application.usecases.user.dto.BlacklistUserResponse;
import com.springboot.configurations.exceptions.AppException;

/**
 * Use Case: Blacklist User
 * 
 * Responsibility: Ban a user from the system (DDD).
 * This is an atomic, reusable operation.
 * 
 * Business Rules:
 * - User must exist in system
 * - Only admin can blacklist users
 * - Reason must be provided for audit trail
 * - Blacklisted users cannot login
 * - Blacklist decision cannot be reversed by this use case (separate unblacklist use case)
 * 
 * Returns: Confirmation with user details
 * Throws: AppException if user not found or operation fails
 * 
 * Future expansion:
 * - UnblacklistUserUseCase (approve after ban)
 * - SuspendUserUseCase (temporary ban)
 * - DisableUserUseCase (admin disable account)
 */
public interface BlacklistUserUseCase {
    
    /**
     * Blacklists (bans) a user from the system
     * 
     * @param request Contains user ID and reason for blacklisting
     * @return Response with blacklisted user details
     * @throws AppException if user not found or already blacklisted
     */
    BlacklistUserResponse blacklist(BlacklistUserRequest request) throws AppException;
}
