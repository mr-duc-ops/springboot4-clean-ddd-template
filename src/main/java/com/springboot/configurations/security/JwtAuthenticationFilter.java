package com.springboot.configurations.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

import lombok.extern.slf4j.Slf4j;

/**
 * Custom authentication filter for JWT token validation.
 * 
 * Purpose:
 * - Extract JWT token from HttpOnly cookie
 * - Validate token using JwtProvider
 * - Set authenticated user in SecurityContext (stateless)
 * - Allow unauthenticated requests to proceed (will be rejected by @PreAuthorize if needed)
 * 
 * Flow:
 * 1. Extract token from cookie named "token"
 * 2. If no token present, skip (public endpoints don't require auth)
 * 3. If token present, validate and extract userId
 * 4. Create Authentication object and set in SecurityContext
 * 5. If validation fails, skip (controller will check @PreAuthorize)
 * 
 * Location: Infrastructure layer
 * Reason: Servlet filter is framework-specific implementation detail
 * 
 * Note:
 * This filter does NOT block unauthenticated requests. It only populates
 * SecurityContext if a valid token is present. Controllers use @PreAuthorize
 * to enforce access control.
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private static final String COOKIE_NAME = "token";

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = extractTokenFromCookie(request);

            if (token != null && !token.isEmpty()) {
                log.debug("Found JWT token in cookie, validating...");
                String userId = jwtProvider.validateTokenAndGetUserId(token);
                log.debug("JWT valid for userId: {}", userId);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                new ArrayList<>()
                        );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from HttpOnly cookie.
     * 
     * Cookie protection:
     * - HttpOnly: JavaScript cannot access (prevents XSS token theft)
     * - Secure: Only sent over HTTPS in production
     * - SameSite: Prevents CSRF token misuse
     * 
     * @param request HTTP request
     * @return Token string if cookie exists, null otherwise
     */
    private String extractTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}