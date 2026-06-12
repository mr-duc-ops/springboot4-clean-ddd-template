package com.springboot.application.usecases.user.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.application.usecases.user.dto.BlacklistUserRequest;
import com.springboot.application.usecases.user.dto.BlacklistUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;

/**
 * Unit tests for BlacklistUserUseCase
 * 
 * Test organization:
 * - Successful blacklist scenarios
 * - User not found scenarios
 * - Already blacklisted scenarios
 * - Invalid input scenarios
 */
@ExtendWith(MockitoExtension.class)
class BlacklistUserUseCaseImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private BlacklistUserUseCaseImpl blacklistUserUseCase;
    
    @Nested
    class SuccessfulBlacklistScenarios {
        
        @Test
        void shouldBlacklistUserSuccessfully() {
            // Arrange
            Long userId = 1L;
            String username = "malicious_user";
            String reason = "Multiple violations of terms of service";
            User user = User.builder()
                .id(userId)
                .username(username)
                .password("$2a$10$hash")
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
            
            User blacklistedUser = User.builder()
                .id(userId)
                .username(username)
                .password("$2a$10$hash")
                .accountStatus(User.AccountStatus.BLACKLISTED)
                .build();
            
            when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(user));
            when(userRepository.save(any(User.class))).thenReturn(blacklistedUser);
            
            // Act
            BlacklistUserResponse response = blacklistUserUseCase.blacklist(
                new BlacklistUserRequest(userId, reason)
            );
            
            // Assert
            assertNotNull(response);
            assertEquals(userId, response.userId());
            assertEquals(username, response.username());
            assertEquals(reason, response.reason());
            verify(userRepository).save(any(User.class));
        }
        
        @Test
        void shouldUpdateUserAccountStatusToBlacklisted() {
            // Arrange
            Long userId = 2L;
            User user = User.builder()
                .id(userId)
                .username("abuser")
                .password("$2a$10$hash")
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
            
            User blacklistedUser = User.builder()
                .id(userId)
                .username("abuser")
                .password("$2a$10$hash")
                .accountStatus(User.AccountStatus.BLACKLISTED)
                .build();
            
            when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(user));
            when(userRepository.save(any(User.class))).thenReturn(blacklistedUser);
            
            // Act
            blacklistUserUseCase.blacklist(
                new BlacklistUserRequest(userId, "Abuse behavior")
            );
            
            // Assert
            verify(userRepository).save(any(User.class));
        }
    }
    
    @Nested
    class UserNotFoundScenarios {
        
        @Test
        void shouldThrowExceptionWhenUserNotFound() {
            // Arrange
            Long userId = 999L;
            when(userRepository.findById(userId)).thenReturn(java.util.Optional.empty());
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                blacklistUserUseCase.blacklist(
                    new BlacklistUserRequest(userId, "Reason")
                )
            );
            assertEquals(ErrorCode.RESOURCE_NOT_FOUND, exception.getErrorCode());
        }
        
        @Test
        void shouldThrowExceptionWhenUserIdIsNull() {
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                blacklistUserUseCase.blacklist(
                    new BlacklistUserRequest(null, "Reason")
                )
            );
            assertEquals(ErrorCode.VALIDATION_ERROR, exception.getErrorCode());
        }
        
        @Test
        void shouldThrowExceptionWhenUserIdIsNegative() {
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                blacklistUserUseCase.blacklist(
                    new BlacklistUserRequest(-1L, "Reason")
                )
            );
            assertEquals(ErrorCode.VALIDATION_ERROR, exception.getErrorCode());
        }
    }
    
    @Nested
    class AlreadyBlacklistedScenarios {
        
        @Test
        void shouldThrowExceptionWhenUserAlreadyBlacklisted() {
            // Arrange
            Long userId = 1L;
            User user = User.builder()
                .id(userId)
                .username("already_banned")
                .password("$2a$10$hash")
                .accountStatus(User.AccountStatus.BLACKLISTED)
                .build();
            
            when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(user));
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                blacklistUserUseCase.blacklist(
                    new BlacklistUserRequest(userId, "Another violation")
                )
            );
            assertEquals(ErrorCode.AUTH_ACCESS_DENIED, exception.getErrorCode());
            assertEquals("User is already blacklisted", exception.getMessage());
        }
    }
}
