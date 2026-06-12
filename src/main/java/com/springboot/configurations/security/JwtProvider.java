package com.springboot.configurations.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class for JWT token generation and validation.
 * 
 * Purpose:
 * - Generate tokens with user ID, issued-at time, and expiration
 * - Validate token signatures and expiration
 * - Extract claims from tokens
 * 
 * Security Notes:
 * - Secret key must be at least 256 bits (32 bytes) for HS256
 * - Token is stateless (no server-side storage needed)
 * - Expiration prevents token replay attacks
 * 
 * Location: Infrastructure layer (not Domain/Application)
 * Reason: Framework-specific JWT implementation detail
 */
@Component
public class JwtProvider {

    private static final String CLAIM_USER_ID = "userId";

    @Value("${app.jwt.expiration-ms:86400000}")
    private long expirationTimeMs;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /**
     * Generate JWT token for given user ID.
     * 
     * Token contains:
     * - userId: embedded claim for authentication
     * - iat (issued-at): current timestamp
     * - exp (expiration): current time + config value
     * - signature: HMAC-SHA256
     * 
     * @param userId User ID to embed in token
     * @return JWT token string (can be placed in HttpOnly cookie)
     */
    public String generateToken(String userId) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTimeMs);

        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * Validate JWT token and return embedded user ID.
     * 
     * Validates:
     * - Signature (uses same secret key)
     * - Expiration time
     * - Presence of userId claim
     * 
     * @param token JWT token to validate
     * @return User ID if token is valid
     * @throws JwtException if token is invalid, expired, or tampered
     */
    public String validateTokenAndGetUserId(String token) throws JwtException {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        Object userIdClaim = claims.get(CLAIM_USER_ID);
        if (userIdClaim == null) {
            throw new JwtException("Missing userId claim in token");
        }

        return userIdClaim.toString();
    }
}