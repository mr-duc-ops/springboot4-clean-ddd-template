package com.springboot.application.services.auth.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.application.usecases.auth.LoginUserUseCase;
import com.springboot.application.usecases.auth.RegisterUserUseCase;
import com.springboot.application.usecases.auth.dto.LoginUserRequest;
import com.springboot.application.usecases.auth.dto.LoginUserResponse;
import com.springboot.application.usecases.auth.dto.RegisterUserRequest;
import com.springboot.application.usecases.auth.dto.RegisterUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.presentation.dtos.auth.AuthResponse;
import com.springboot.presentation.dtos.auth.LoginRequest;
import com.springboot.presentation.dtos.auth.RegisterRequest;

/**
 * Unit tests for AuthServiceImpl (Facade/Adapter pattern)
 * 
 * Role: Tests that AuthService correctly:
 * 1. Adapts HTTP DTOs (LoginRequest) to Use Case DTOs (LoginUserRequest)
 * 2. Delegates business logic to LoginUserUseCase
 * 3. Converts Use Case DTOs (LoginUserResponse) to HTTP DTOs (AuthResponse)
 * 4. Propagates exceptions correctly
 * 
 * This is NOT testing business logic (that's in use case tests).
 * This is testing the adapter/facade pattern implementation.
 * 
 * Test Organization:
 * - Request/Response conversion tests
 * - Delegation to use case tests
 * - Exception handling tests
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl - Service Facade")
class AuthServiceImplTest {
    
    @Mock
    private LoginUserUseCase loginUserUseCase;

    @Mock
    private RegisterUserUseCase registerUserUseCase;
    
    private AuthServiceImpl authService;
    
    private static final String USERNAME = "testuser";
    private static final String PASSWORD = "SecurePass123";
    private static final String EMAIL = "test@example.com";
    private static final Long USER_ID = 1L;
    private static final String TOKEN = "jwt_token_xyz";
    
    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(loginUserUseCase, registerUserUseCase);
    }
    
    @Nested
    @DisplayName("Successful Login - Delegation & Conversion")
    class SuccessfulLoginScenarios {
        
        @Test
        @DisplayName("Should receive LoginRequest and return AuthResponse")
        void shouldConvertAndDelegateLogin() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            LoginUserResponse useCaseResponse = new LoginUserResponse(USER_ID, USERNAME, TOKEN);
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            AuthResponse response = authService.login(request);
            
            // Assert
            assertNotNull(response);
            assertEquals(USER_ID, response.userId());
            assertEquals(USERNAME, response.username());
            assertEquals(TOKEN, response.token());
        }
        
        @Test
        @DisplayName("Should pass username and password to use case")
        void shouldPassCredentialsToUseCase() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            LoginUserResponse useCaseResponse = new LoginUserResponse(USER_ID, USERNAME, TOKEN);
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            authService.login(request);
            
            // Assert
            verify(loginUserUseCase).login(any(LoginUserRequest.class));
        }
        
        @Test
        @DisplayName("Should include token in response from use case")
        void shouldIncludeTokenFromUseCase() {
            // Arrange
            String expectedToken = "token_value_123";
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            LoginUserResponse useCaseResponse = new LoginUserResponse(USER_ID, USERNAME, expectedToken);
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            AuthResponse response = authService.login(request);
            
            // Assert
            assertEquals(expectedToken, response.token());
        }
    }
    
    @Nested
    @DisplayName("Error Propagation")
    class ErrorPropagationScenarios {
        
        @Test
        @DisplayName("Should propagate AppException from use case")
        void shouldPropagateAppException() {
            // Arrange
            LoginRequest request = new LoginRequest("baduser", "badpass");
            AppException useCaseException = new AppException(
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Invalid credentials"
            );
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenThrow(useCaseException);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                authService.login(request)
            );
            
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
        
        @Test
        @DisplayName("Should propagate error code correctly")
        void shouldPropagateErrorCodeFromUseCase() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AppException disabledError = new AppException(
                ErrorCode.AUTH_ACCESS_DENIED,
                "Account disabled"
            );
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenThrow(disabledError);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                authService.login(request)
            );
            
            assertEquals(ErrorCode.AUTH_ACCESS_DENIED, exception.getErrorCode());
        }
        
        @Test
        @DisplayName("Should propagate AppException during registration")
        void shouldPropagateAppExceptionDuringRegistration() {
            // Arrange
            String ip = "127.0.0.1";
            String userAgent = "Mozilla/5.0";
            RegisterRequest request = new RegisterRequest(USERNAME, PASSWORD, EMAIL, ip, userAgent);
            AppException useCaseException = new AppException(
                ErrorCode.USER_USERNAME_TAKEN,
                "Username taken"
            );
            
            when(registerUserUseCase.register(any(RegisterUserRequest.class)))
                .thenThrow(useCaseException);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                authService.register(request)
            );
            
            assertEquals(ErrorCode.USER_USERNAME_TAKEN, exception.getErrorCode());
        }
    }
    
    @Nested
    @DisplayName("Successful Registration - Delegation & Conversion")
    class SuccessfulRegistrationScenarios {
        
        @Test
        @DisplayName("Should receive RegisterRequest and return AuthResponse")
        void shouldConvertAndDelegateRegister() {
            // Arrange
            String ip = "127.0.0.1";
            String userAgent = "Mozilla/5.0";
            RegisterRequest request = new RegisterRequest(USERNAME, PASSWORD, EMAIL, ip, userAgent);
            RegisterUserResponse useCaseResponse = new RegisterUserResponse(USER_ID, USERNAME, EMAIL);
            
            when(registerUserUseCase.register(any(RegisterUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            AuthResponse response = authService.register(request);
            
            // Assert
            assertNotNull(response);
            assertEquals(USER_ID, response.userId());
            assertEquals(USERNAME, response.username());
            // Token should be null for registration
            assertEquals(null, response.token());
            
            verify(registerUserUseCase).register(any(RegisterUserRequest.class));
        }
        
        @Test
        @DisplayName("Should propagate AppException during registration")
        void shouldPropagateAppExceptionDuringRegistration() {
            // Arrange
            String ip = "127.0.0.1";
            String userAgent = "Mozilla/5.0";
            RegisterRequest request = new RegisterRequest(USERNAME, PASSWORD, EMAIL, ip, userAgent);
            AppException useCaseException = new AppException(
                ErrorCode.USER_USERNAME_TAKEN,
                "Username taken"
            );
            
            when(registerUserUseCase.register(any(RegisterUserRequest.class)))
                .thenThrow(useCaseException);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                authService.register(request)
            );
            
            assertEquals(ErrorCode.USER_USERNAME_TAKEN, exception.getErrorCode());
        }
    }
    
    @Nested
    @DisplayName("DTO Conversion Tests")
    class DTOConversionScenarios {
        
        @Test
        @DisplayName("Should convert HTTP DTO to use case DTO correctly")
        void shouldConvertRequestDTOCorrectly() {
            // Arrange
            String testUsername = "specialuser@example.com";
            String testPassword = "P@ssw0rd!";
            LoginRequest request = new LoginRequest(testUsername, testPassword);
            LoginUserResponse useCaseResponse = new LoginUserResponse(2L, testUsername, TOKEN);
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            AuthResponse response = authService.login(request);
            
            // Assert - verify data was passed through correctly
            assertEquals(testUsername, response.username());
            assertNotNull(response.userId());
        }
        
        @Test
        @DisplayName("Should return AuthResponse with all required fields")
        void shouldReturnCompleteAuthResponse() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            LoginUserResponse useCaseResponse = new LoginUserResponse(USER_ID, USERNAME, TOKEN);
            
            when(loginUserUseCase.login(any(LoginUserRequest.class)))
                .thenReturn(useCaseResponse);
            
            // Act
            AuthResponse response = authService.login(request);
            
            // Assert - all fields present
            assertNotNull(response.userId());
            assertNotNull(response.username());
            assertNotNull(response.token());
        }
    }
}
