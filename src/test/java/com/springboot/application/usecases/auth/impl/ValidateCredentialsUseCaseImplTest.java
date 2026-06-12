package com.springboot.application.usecases.auth.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.application.usecases.auth.dto.ValidateCredentialsRequest;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;
import com.springboot.domain.services.PasswordHasher;

@ExtendWith(MockitoExtension.class)
@DisplayName("ValidateCredentialsUseCaseImpl Unit Tests")
class ValidateCredentialsUseCaseImplTest {
    
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;
    
    @InjectMocks
    private ValidateCredentialsUseCaseImpl validateCredentialsUseCase;
    
    private final String USERNAME = "testuser";
    private final String PASSWORD = "password123";
    private final String HASHED_PASSWORD = "hashedPassword";

    @BeforeEach
    void setUp() {
    }
    
    @Nested
    @DisplayName("Successful Validation Scenarios")
    class SuccessfulValidationScenarios {
        
        @Test
        @DisplayName("Should validate correct credentials")
        void shouldValidateCorrectCredentials() {
            User user = User.builder()
                .id(1L)
                .username(USERNAME)
                .password(HASHED_PASSWORD)
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
            
            when(userRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(user));
            when(passwordHasher.matches(PASSWORD, HASHED_PASSWORD)).thenReturn(true);
            
            ValidateCredentialsResponse response = validateCredentialsUseCase.validate(
                new ValidateCredentialsRequest(USERNAME, PASSWORD)
            );
            
            assertNotNull(response);
            assertEquals(1L, response.userId());
            assertEquals(USERNAME, response.username());
            verify(userRepository).findByUsername(USERNAME);
        }
    }

    @Nested
    @DisplayName("Username Not Found Scenarios")
    class UsernameNotFoundScenarios {
        
        @Test
        @DisplayName("Should throw exception when username not found")
        void shouldThrowExceptionWhenUsernameNotFound() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.empty());
            
            AppException exception = assertThrows(AppException.class, () ->
                validateCredentialsUseCase.validate(
                    new ValidateCredentialsRequest(USERNAME, PASSWORD)
                )
            );
            
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
    }

    @Nested
    @DisplayName("Invalid Password Scenarios")
    class InvalidPasswordScenarios {
        
        @Test
        @DisplayName("Should throw exception when password incorrect")
        void shouldThrowExceptionWhenPasswordIncorrect() {
            User user = User.builder()
                .id(1L)
                .username(USERNAME)
                .password(HASHED_PASSWORD)
                .accountStatus(User.AccountStatus.ACTIVE)
                .build();
            
            when(userRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(user));
            when(passwordHasher.matches(PASSWORD, HASHED_PASSWORD)).thenReturn(false);
            
            AppException exception = assertThrows(AppException.class, () ->
                validateCredentialsUseCase.validate(
                    new ValidateCredentialsRequest(USERNAME, PASSWORD)
                )
            );
            
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
    }

    @Nested
    @DisplayName("Account Status Scenarios")
    class AccountStatusScenarios {
        
        @Test
        @DisplayName("Should throw exception when account blacklisted")
        void shouldThrowExceptionWhenAccountBlacklisted() {
            User user = User.builder()
                .id(1L)
                .username(USERNAME)
                .accountStatus(User.AccountStatus.BLACKLISTED)
                .build();
            
            when(userRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(user));
            
            AppException exception = assertThrows(AppException.class, () ->
                validateCredentialsUseCase.validate(
                    new ValidateCredentialsRequest(USERNAME, PASSWORD)
                )
            );
            
            assertEquals(ErrorCode.AUTH_ACCESS_DENIED, exception.getErrorCode());
        }

        @Test
        @DisplayName("Should throw exception when account disabled")
        void shouldThrowExceptionWhenAccountDisabled() {
            User user = User.builder()
                .id(1L)
                .username(USERNAME)
                .password(HASHED_PASSWORD)
                .accountStatus(User.AccountStatus.DISABLED)
                .build();
            
            when(userRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(user));
            when(passwordHasher.matches(PASSWORD, HASHED_PASSWORD)).thenReturn(true);
            
            AppException exception = assertThrows(AppException.class, () ->
                validateCredentialsUseCase.validate(
                    new ValidateCredentialsRequest(USERNAME, PASSWORD)
                )
            );
            
            assertEquals(ErrorCode.AUTH_ACCESS_DENIED, exception.getErrorCode());
        }
    }
}
