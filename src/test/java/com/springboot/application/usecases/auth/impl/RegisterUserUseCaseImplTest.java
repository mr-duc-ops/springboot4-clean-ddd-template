package com.springboot.application.usecases.auth.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.application.usecases.auth.dto.RegisterUserRequest;
import com.springboot.application.usecases.auth.dto.RegisterUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;
import com.springboot.domain.services.PasswordHasher;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterUserUseCaseImpl Unit Tests")
class RegisterUserUseCaseImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private RegisterUserUseCaseImpl registerUserUseCase;

    private RegisterUserRequest validRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterUserRequest("newuser", "Password123!", "user@example.com", "127.0.0.1", "Mozilla/5.0");
        
        savedUser = User.builder()
            .id(1L)
            .username("newuser")
            .email("user@example.com")
            .accountStatus(User.AccountStatus.ACTIVE)
            .build();
    }

    @Nested
    @DisplayName("Successful Registration Scenarios")
    class SuccessfulRegistrationScenarios {

        @Test
        @DisplayName("Should successfully register a new user")
        void shouldRegisterSuccessfully() {
            // Arrange
            when(passwordHasher.hash(validRequest.password())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            // Act
            RegisterUserResponse response = registerUserUseCase.register(validRequest);

            // Assert
            assertNotNull(response);
            assertEquals(1L, response.userId());
            assertEquals("newuser", response.username());
            assertEquals("user@example.com", response.email());

            verify(passwordHasher).hash("Password123!");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should register successfully when email is null")
        void shouldRegisterSuccessfullyWithoutEmail() {
            // Arrange
            RegisterUserRequest requestWithoutEmail = new RegisterUserRequest("newuser", "Password123!", null, "127.0.0.1", "Mozilla/5.0");
            User savedWithoutEmail = User.builder().id(1L).username("newuser").build();
            
            when(passwordHasher.hash(requestWithoutEmail.password())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(savedWithoutEmail);

            // Act
            RegisterUserResponse response = registerUserUseCase.register(requestWithoutEmail);

            // Assert
            assertNotNull(response);
            assertEquals(1L, response.userId());
            assertEquals("newuser", response.username());
            assertNull(response.email());
        }
    }

    @Nested
    @DisplayName("Failure Scenarios")
    class FailureScenarios {

        @Test
        @DisplayName("Should throw exception when username already exists")
        void shouldThrowExceptionWhenUsernameTaken() {
            // Arrange
            when(passwordHasher.hash(validRequest.password())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenThrow(
                new org.springframework.dao.DataIntegrityViolationException("duplicate key value violates unique constraint \"users_username_key\"")
            );

            // Act & Assert
            AppException exception = assertThrows(AppException.class, 
                () -> registerUserUseCase.register(validRequest));

            assertEquals(ErrorCode.USER_USERNAME_TAKEN, exception.getErrorCode());
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void shouldThrowExceptionWhenEmailTaken() {
            // Arrange
            when(passwordHasher.hash(validRequest.password())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenThrow(
                new org.springframework.dao.DataIntegrityViolationException("duplicate key value violates unique constraint \"users_email_key\"")
            );

            // Act & Assert
            AppException exception = assertThrows(AppException.class, 
                () -> registerUserUseCase.register(validRequest));

            assertEquals(ErrorCode.USER_EMAIL_TAKEN, exception.getErrorCode());
        }
    }
}
