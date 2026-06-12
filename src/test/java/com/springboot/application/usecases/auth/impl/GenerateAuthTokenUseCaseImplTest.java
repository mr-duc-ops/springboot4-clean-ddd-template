package com.springboot.application.usecases.auth.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.application.usecases.auth.dto.GenerateAuthTokenRequest;
import com.springboot.application.usecases.auth.dto.GenerateAuthTokenResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.configurations.security.JwtProvider;

/**
 * Unit tests for GenerateAuthTokenUseCase
 * 
 * Test organization:
 * - Successful token generation
 * - Invalid user ID scenarios
 * - Token generation failure scenarios
 */
@ExtendWith(MockitoExtension.class)
class GenerateAuthTokenUseCaseImplTest {
    
    @Mock
    private JwtProvider jwtProvider;
    
    @InjectMocks
    private GenerateAuthTokenUseCaseImpl generateAuthTokenUseCase;
    
    @Nested
    class SuccessfulTokenGenerationScenarios {
        
        @Test
        void shouldGenerateValidToken() {
            // Arrange
            Long userId = 1L;
            String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
            when(jwtProvider.generateToken("1")).thenReturn(expectedToken);
            
            // Act
            GenerateAuthTokenResponse response = generateAuthTokenUseCase.generate(
                new GenerateAuthTokenRequest(userId)
            );
            
            // Assert
            assertNotNull(response);
            assertEquals(expectedToken, response.token());
            verify(jwtProvider).generateToken("1");
        }
        
        @Test
        void shouldGenerateTokenForDifferentUsers() {
            // Arrange
            Long userId = 42L;
            String expectedToken = "token_for_user_42";
            when(jwtProvider.generateToken("42")).thenReturn(expectedToken);
            
            // Act
            GenerateAuthTokenResponse response = generateAuthTokenUseCase.generate(
                new GenerateAuthTokenRequest(userId)
            );
            
            // Assert
            assertEquals(expectedToken, response.token());
            verify(jwtProvider).generateToken("42");
        }
    }
    
    @Nested
    class InvalidUserIdScenarios {
        
        @Test
        void shouldThrowExceptionWhenUserIdIsNull() {
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                generateAuthTokenUseCase.generate(
                    new GenerateAuthTokenRequest(null)
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
        
        @Test
        void shouldThrowExceptionWhenUserIdIsZero() {
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                generateAuthTokenUseCase.generate(
                    new GenerateAuthTokenRequest(0L)
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
        
        @Test
        void shouldThrowExceptionWhenUserIdIsNegative() {
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                generateAuthTokenUseCase.generate(
                    new GenerateAuthTokenRequest(-5L)
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
        }
    }
    
    @Nested
    class TokenGenerationFailureScenarios {
        
        @Test
        void shouldThrowExceptionWhenJwtProviderFails() {
            // Arrange
            Long userId = 1L;
            when(jwtProvider.generateToken("1"))
                .thenThrow(new RuntimeException("JWT signing failed"));
            
            // Act & Assert
            AppException exception = assertThrows(AppException.class, () ->
                generateAuthTokenUseCase.generate(
                    new GenerateAuthTokenRequest(userId)
                )
            );
            assertEquals(ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getErrorCode());
            assertEquals("Failed to generate authentication token", exception.getMessage());
        }
    }
}
