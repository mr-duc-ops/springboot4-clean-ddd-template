package com.springboot.presentation.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.springboot.application.services.auth.AuthService;
import com.springboot.base.response.ApiResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.presentation.dtos.auth.AuthResponse;
import com.springboot.presentation.dtos.auth.LoginRequest;
import com.springboot.presentation.dtos.auth.RegisterRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Unit tests for AuthController (Presentation Layer)
 * 
 * Role: Tests that controller correctly:
 * 1. Validates request format
 * 2. Delegates to AuthService
 * 3. Extracts token from response
 * 4. Sets HttpOnly cookie
 * 5. Returns HTTP response with ApiResponse envelope
 * 6. Propagates exceptions to GlobalExceptionHandler
 * 
 * This is NOT testing business logic (that's in use cases and services).
 * This is testing HTTP layer concerns: request handling, response formatting, cookies.
 * 
 * Test Organization:
 * - Request delegation tests
 * - Response handling and formatting tests
 * - Exception handling tests
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController - Login Endpoint Unit Tests")
class AuthControllerTest {
    
    @Mock
    private AuthService authService;
    
    @Mock
    private HttpServletResponse httpResponse;
    
    @Mock
    private HttpServletRequest httpRequest;
    
    private AuthController authController;
    
    private static final String USERNAME = "testuser";
    private static final String PASSWORD = "SecurePass123";
    private static final Long USER_ID = 1L;
    private static final String TOKEN = "jwt_token_xyz";
    private static final String LOGIN_ENDPOINT = "/api/v1/auth/login";
    private static final String REGISTER_ENDPOINT = "/api/v1/auth/register";
    
    @BeforeEach
    void setUp() {
        authController = new AuthController(authService);
        org.springframework.test.util.ReflectionTestUtils.setField(authController, "cookieSecure", true);
        org.springframework.test.util.ReflectionTestUtils.setField(authController, "cookieSameSite", "Strict");
        org.springframework.test.util.ReflectionTestUtils.setField(authController, "jwtExpirationMs", 86400000L);
    }
    
    private void setupHttpRequestMock() {
        when(httpRequest.getRequestURI()).thenReturn(LOGIN_ENDPOINT);
    }
    
    @Nested
    @DisplayName("Login Request Delegation")
    class LoginRequestDelegation {
        
        @BeforeEach
        void setUp() {
            setupHttpRequestMock();
        }
        
        @Test
        @DisplayName("Should call AuthService.login with LoginRequest")
        void shouldCallServiceWithLoginRequest() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, TOKEN);
            
            when(authService.login(any(LoginRequest.class)))
                .thenReturn(serviceResponse);
            
            // Act
            authController.login(request, httpResponse, httpRequest);
            
            // Assert
            verify(authService, times(1)).login(any(LoginRequest.class));
        }
        
        @Test
        @DisplayName("Should pass LoginRequest unchanged to service")
        void shouldPassRequestUnchanged() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, TOKEN);
            
            when(authService.login(request)).thenReturn(serviceResponse);
            
            // Act
            authController.login(request, httpResponse, httpRequest);
            
            // Assert
            verify(authService).login(request);
        }
    }
    
    @Nested
    @DisplayName("Response Handling")
    class ResponseHandling {
        
        @BeforeEach
        void setUp() {
            setupHttpRequestMock();
        }
        
        @Test
        @DisplayName("Should return AuthResponse in ApiResponse envelope")
        void shouldReturnAuthResponseInEnvelope() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, TOKEN);
            
            when(authService.login(any(LoginRequest.class)))
                .thenReturn(serviceResponse);
            
            // Act
            ResponseEntity<ApiResponse<AuthResponse>> result = 
                authController.login(request, httpResponse, httpRequest);
            
            // Assert
            assertNotNull(result);
            assertNotNull(result.getBody());
            assertTrue(result.getBody().success());
        }
        
        @Test
        @DisplayName("Should return HTTP 200 OK on successful login")
        void shouldReturnOkStatus() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, TOKEN);
            
            when(authService.login(any(LoginRequest.class)))
                .thenReturn(serviceResponse);
            
            // Act
            ResponseEntity<ApiResponse<AuthResponse>> result = 
                authController.login(request, httpResponse, httpRequest);
            
            // Assert
            assertEquals(200, result.getStatusCode().value());
        }
        
        @Test
        @DisplayName("Should extract JWT token from service response and set cookie")
        void shouldExtractTokenFromResponseAndSetCookie() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            String expectedToken = "extracted_token_value";
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, expectedToken);
            
            when(authService.login(any(LoginRequest.class)))
                .thenReturn(serviceResponse);
            
            // Act
            authController.login(request, httpResponse, httpRequest);
            
            // Assert: Verify cookie was set with token from response
            verify(httpResponse).addHeader(
                eq("Set-Cookie"),
                ArgumentMatchers.argThat(cookie -> 
                    cookie.contains("Authorization=" + expectedToken) && 
                    cookie.contains("HttpOnly")
                )
            );
        }
        
        @Test
        @DisplayName("Should set HttpOnly cookie with security flags")
        void shouldSetSecureCookie() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, PASSWORD);
            AuthResponse serviceResponse = new AuthResponse(USER_ID, USERNAME, TOKEN);
            
            when(authService.login(any(LoginRequest.class)))
                .thenReturn(serviceResponse);
            
            // Act
            authController.login(request, httpResponse, httpRequest);
            
            // Assert
            verify(httpResponse).addHeader(
                eq("Set-Cookie"),
                ArgumentMatchers.argThat(cookie -> 
                    cookie.contains("HttpOnly") && 
                    cookie.contains("Secure") && 
                    cookie.contains("SameSite=Strict") &&
                    cookie.contains("Path=/")
                )
            );
        }
    }
    
    @Nested
    @DisplayName("Exception Handling")
    class ExceptionHandling {
        
        @Test
        @DisplayName("Should let AppException bubble up to GlobalExceptionHandler")
        void shouldPropagateAppException() {
            // Arrange
            LoginRequest request = new LoginRequest(USERNAME, "wrongpass");
            
            when(authService.login(any(LoginRequest.class)))
                .thenThrow(new AppException(
                    ErrorCode.AUTH_INVALID_CREDENTIALS,
                    "Invalid credentials"
                ));
            
            // Act & Assert
            assertThrows(AppException.class, () -> {
                authController.login(request, httpResponse, httpRequest);
            });
        }
    }
    
    @Nested
    @DisplayName("Registration Endpoint")
    class RegistrationEndpoint {
        
        @Test
        @DisplayName("Should return 201 Created on successful registration")
        void shouldReturnCreatedOnRegistration() {
            // Arrange
            String email = "test@example.com";
            RegisterRequest request = new RegisterRequest(USERNAME, PASSWORD, email, null, null);
            AuthResponse authResponse = new AuthResponse(USER_ID, USERNAME, null);
            
            when(authService.register(any(RegisterRequest.class)))
                .thenReturn(authResponse);
            when(httpRequest.getRequestURI()).thenReturn(REGISTER_ENDPOINT);
            when(httpRequest.getRemoteAddr()).thenReturn("127.0.0.1");
            when(httpRequest.getHeader("User-Agent")).thenReturn("Mozilla/5.0");
            
            // Act
            ResponseEntity<ApiResponse<AuthResponse>> responseEntity = 
                authController.register(request, httpRequest);
                
            // Assert
            assertEquals(201, responseEntity.getStatusCode().value());
            assertNotNull(responseEntity.getBody());
            assertEquals(USERNAME, responseEntity.getBody().data().username());
            
            verify(authService).register(any(RegisterRequest.class));
        }
    }
}
