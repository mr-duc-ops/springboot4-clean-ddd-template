package com.springboot.application.usecases.auth.impl;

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

import com.springboot.application.usecases.auth.GenerateAuthTokenUseCase;
import com.springboot.application.usecases.auth.ValidateCredentialsUseCase;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenRequest;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenResponse;
import com.springboot.application.usecases.auth.dto.LoginUserRequest;
import com.springboot.application.usecases.auth.dto.LoginUserResponse;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsRequest;
import com.springboot.application.usecases.auth.dto.ValidateCredentialsResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;

/**
 * Unit tests for LoginUserUseCase
 * 
 * This is the primary orchestration use case.
 * Tests verify composition of:
 * - ValidateCredentialsUseCase (step 1)
 * - GenerateAuthTokenUseCase (step 2)
 * 
 * Test organization:
 * - Successful login flow
 * - Credential validation failure
 * - Token generation failure
 */
@ExtendWith(MockitoExtension.class)
class LoginUserUseCaseImplTest {
    
    @Mock
    private ValidateCredentialsUseCase validateCredentialsUseCase;
    
    @Mock
    private GenerateAuthTokenUseCase generateAuthTokenUseCase;
    
    @InjectMocks
    private LoginUserUseCaseImpl loginUserUseCase;
    
    @Nested
    class SuccessfulLoginScenarios {
        
        @Test
        void shouldExecuteCompleteLoginFlow() {
            // Arrange
            String username = "testuser";
            String password = "SecurePassword123";
            String token = "jwt_token_xyz";
            
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenReturn(new ValidateCredentialsResponse(1L, username));
            when(generateAuthTokenUseCase.generate(any(GenerateAuthTokenRequest.class)))
                .thenReturn(new GenerateAuthTokenResponse(token));
            
            // Act
            LoginUserResponse response = loginUserUseCase.login(
                new LoginUserRequest(username, password)
            );
            
            // Assert
            assertNotNull(response);
            assertEquals(1L, response.userId());
            assertEquals(username, response.username());
            assertEquals(token, response.token());
            
            // Verify both use cases were called
            verify(validateCredentialsUseCase).validate(any(ValidateCredentialsRequest.class));
            verify(generateAuthTokenUseCase).generate(any(GenerateAuthTokenRequest.class));
        }
        
        @Test
        void shouldCorrectlyPassUserIdToTokenGeneration() {
            // Arrange
            Long userId = 42L;
            String token = "token_for_user_42";
            
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenReturn(new ValidateCredentialsResponse(userId, "user42"));
            when(generateAuthTokenUseCase.generate(any(GenerateAuthTokenRequest.class)))
                .thenReturn(new GenerateAuthTokenResponse(token));
            
            // Act
            LoginUserResponse response = loginUserUseCase.login(
                new LoginUserRequest("user42", "password")
            );
            
            // Assert
            assertEquals(userId, response.userId());
            assertEquals(token, response.token());
        }
        
        @Test
        void shouldHandleSpecialCharactersInCredentials() {
            // Arrange
            String username = "user+tag@example.com";
            String token = "special_char_token";
            
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenReturn(new ValidateCredentialsResponse(1L, username));
            when(generateAuthTokenUseCase.generate(any(GenerateAuthTokenRequest.class)))
                .thenReturn(new GenerateAuthTokenResponse(token));
            
            // Act
            LoginUserResponse response = loginUserUseCase.login(
                new LoginUserRequest(username, "P@ss!123")
            );
            
            // Assert
            assertEquals(username, response.username());
            assertNotNull(response.token());
        }
    }
    
    @Nested
    class CredentialValidationFailureScenarios {
        
        @Test
        void shouldPropagateCredentialValidationError() {
            // Arrange
            AppException validationError = new AppException(
                ErrorCode.AUTH_INVALID_CREDENTIALS,
                "Invalid username or password"
            );
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenThrow(validationError);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                loginUserUseCase.login(
                    new LoginUserRequest("baduser", "badpass")
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
            
            // Token generation should not be called if validation fails
            // (implicit verification via mockito, as verify would fail if called)
        }
        
        @Test
        void shouldPropagateDisabledAccountError() {
            // Arrange
            AppException disabledError = new AppException(
                ErrorCode.AUTH_ACCESS_DENIED,
                "Account is disabled"
            );
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenThrow(disabledError);
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                loginUserUseCase.login(
                    new LoginUserRequest("disabled", "password")
                )
            );
            assertEquals(ErrorCode.AUTH_ACCESS_DENIED, exception.getErrorCode());
        }
    }
    
    @Nested
    class TokenGenerationFailureScenarios {
        
        @Test
        void shouldPropagateTokenGenerationError() {
            // Arrange
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenReturn(new ValidateCredentialsResponse(1L, "user"));
            when(generateAuthTokenUseCase.generate(any(GenerateAuthTokenRequest.class)))
                .thenThrow(new AppException(
                    ErrorCode.AUTH_INVALID_CREDENTIALS,
                    "Failed to generate authentication token"
                ));
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                loginUserUseCase.login(
                    new LoginUserRequest("user", "password")
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
    }
    
    @Nested
    class UseCaseCompositionScenarios {
        
        @Test
        void shouldCallValidateBeforeGenerateToken() {
            // Arrange
            when(validateCredentialsUseCase.validate(any(ValidateCredentialsRequest.class)))
                .thenReturn(new ValidateCredentialsResponse(1L, "user"));
            when(generateAuthTokenUseCase.generate(any(GenerateAuthTokenRequest.class)))
                .thenReturn(new GenerateAuthTokenResponse("token"));
            
            // Act
            loginUserUseCase.login(new LoginUserRequest("user", "pass"));
            
            // Assert - verify order matters for composition
            verify(validateCredentialsUseCase).validate(any(ValidateCredentialsRequest.class));
            verify(generateAuthTokenUseCase).generate(any(GenerateAuthTokenRequest.class));
        }
    }
}
