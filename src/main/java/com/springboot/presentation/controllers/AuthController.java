package com.springboot.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.application.services.auth.AuthService;
import com.springboot.base.response.ApiResponse;
import com.springboot.presentation.dtos.auth.AuthResponse;
import com.springboot.presentation.dtos.auth.LoginRequest;
import com.springboot.presentation.dtos.auth.RegisterRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/v1/auth")
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @org.springframework.beans.factory.annotation.Value("${app.jwt.cookie.secure:true}")
    private boolean cookieSecure;

    @org.springframework.beans.factory.annotation.Value("${app.jwt.cookie.same-site:Strict}")
    private String cookieSameSite;

    @org.springframework.beans.factory.annotation.Value("${app.jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(
        summary = "User login",
        description = "Authenticate user with username and password. JWT is returned in HttpOnly cookie."
    )
    @ApiResponses({

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Login successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Bad Request - validation error or malformed request",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "Validation Error",
                    value = """
                    {
                      "success": false,
                      "message": "Validation failed",
                      "error": {
                        "code": "VALIDATION_ERROR",
                        "message": "Username must not be blank"
                      }
                    }
                    """
                )
            )
        ),

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Authentication failed",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "Invalid Credentials",
                    value = """
                    {
                      "success": false,
                      "message": "Authentication failed",
                      "error": {
                        "code": "AUTH_INVALID_CREDENTIALS",
                        "message": "Invalid username or password"
                      }
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse httpResponse,
            HttpServletRequest httpRequest) {

        AuthResponse response = authService.login(request);

        setJwtCookie(httpResponse, response.token());

        return ApiResponse.ok("Login successful", response, httpRequest);
    }

    @PostMapping("/register")
    @Operation(
        summary = "User registration",
        description = "Create new user account with username, password and email."
    )
    @ApiResponses({

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "User created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Bad Request - validation error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "Validation Error",
                    value = """
                    {
                      "success": false,
                      "message": "Validation failed",
                      "error": {
                        "code": "VALIDATION_ERROR",
                        "message": "Email format is invalid"
                      }
                    }
                    """
                )
            )
        ),

        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Conflict - user already exists",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "User Exists",
                    value = """
                    {
                      "success": false,
                      "message": "Registration failed",
                      "error": {
                        "code": "USER_ALREADY_EXISTS",
                        "message": "Username or email already exists"
                      }
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        RegisterRequest enrichedRequest = new RegisterRequest(
            request.username(),
            request.password(),
            request.email(),
            ip,
            userAgent
        );

        AuthResponse response = authService.register(enrichedRequest);

        return ApiResponse.created("Registration successful", response, httpRequest);
    }

    // ========================= COOKIE =========================

    private void setJwtCookie(HttpServletResponse response, String token) {
        long maxAgeSeconds = jwtExpirationMs / 1000;
        String secureFlag = cookieSecure ? "; Secure" : "";

        String cookieValue = String.format(
            "%s; Path=/; HttpOnly%s; SameSite=%s; Max-Age=%d",
            token, secureFlag, cookieSameSite, maxAgeSeconds
        );

        response.addHeader("Set-Cookie", "Authorization=" + cookieValue);
    }
}