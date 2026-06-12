package com.springboot.domain.entities;

import com.springboot.domain.base.DomainEvent;
import com.springboot.domain.services.PasswordHasher;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * User domain entity - represents a user in the system.
 * 
 * This is a domain entity (not a DTO) mapped from the 'users' table.
 * Contains business logic for password verification and account status.
 * 
 * Design principles (Domain-Driven Design):
 * - Rich Domain Model: Encapsulates creation rules and business logic
 * - Domain Events: Tracks changes that have external side effects
 * - Framework Independence: No direct dependency on Spring Security in domain logic
 */
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@Builder
public class User {
    
    private Long id;
    private String username;
    private String password; // Stored as hashed string
    private String email;
    private LocalDateTime createdAt;
    
    // Account status fields
    private AccountStatus accountStatus;

    // Operational metadata
    private String registrationIp;
    private String userAgent;

    // Domain events storage
    @Builder.Default
    private final List<DomainEvent> domainEvents = new ArrayList<>();
    
    /**
     * Domain static factory method for creating a new user.
     * Encapsulates creation rules like default status and mandatory fields.
     */
    public static User create(String username, String hashedPassword, String email, String ip, String userAgent) {
        return User.builder()
                .username(username)
                .password(hashedPassword)
                .email(email)
                .accountStatus(AccountStatus.ACTIVE)
                .registrationIp(ip)
                .userAgent(userAgent)
                .createdAt(LocalDateTime.now())
                .build();
    }

    /**
     * Domain static factory method for rehydrating an existing user from the database.
     * Bypasses standard business creation rules.
     */
    public static User restore(Long id, String username, String password, String email, 
                               AccountStatus accountStatus, String registrationIp, 
                               String userAgent, LocalDateTime createdAt) {
        return User.builder()
                .id(id)
                .username(username)
                .password(password)
                .email(email)
                .accountStatus(accountStatus)
                .registrationIp(registrationIp)
                .userAgent(userAgent)
                .createdAt(createdAt)
                .build();
    }

    /**
     * State transition: Blacklist user.
     */
    public void blacklist() {
        this.accountStatus = AccountStatus.BLACKLISTED;
    }

    /**
     * State transition: Suspend user.
     */
    public void suspend() {
        this.accountStatus = AccountStatus.SUSPENDED;
    }

    /**
     * State transition: Activate user.
     */
    public void activate() {
        this.accountStatus = AccountStatus.ACTIVE;
    }
    
    /**
     * State transition: Set user to pending verification.
     */
    public void markPendingVerification() {
        this.accountStatus = AccountStatus.PENDING_VERIFICATION;
    }

    /**
     * Setter for ID, needed after database insertion.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Record a domain event for this user.
     */
    public void addEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }

    /**
     * Clear all recorded domain events.
     */
    public void clearEvents() {
        this.domainEvents.clear();
    }

    /**
     * Get an unmodifiable view of domain events.
     */
    public List<DomainEvent> getEvents() {
        return Collections.unmodifiableList(domainEvents);
    }
    
    /**
     * Verify if the provided plain-text password matches the stored hash.
     * 
     * Uses a domain service (PasswordHasher) to keep domain logic clean.
     */
    public boolean verifyPassword(String rawPassword, PasswordHasher hasher) {
        if (rawPassword == null || this.password == null) {
            return false;
        }
        return hasher.matches(rawPassword, this.password);
    }

    /**
     * Check if user account is active and can perform actions.
     */
    public boolean isLoginEnabled() {
        return accountStatus == AccountStatus.ACTIVE;
    }
    
    /**
     * Check if user account is blacklisted (banned from system).
     */
    public boolean isBlacklisted() {
        return accountStatus == AccountStatus.BLACKLISTED;
    }
    
    /**
     * Account status enumeration (Domain value object).
     */
    public enum AccountStatus {
        PENDING_VERIFICATION,   // User has registered but not yet activated
        ACTIVE,                 // User account is active and can login
        DISABLED,               // User account is disabled by admin
        BLACKLISTED,            // User is banned from the system
        SUSPENDED               // User account is temporarily suspended
    }
}
