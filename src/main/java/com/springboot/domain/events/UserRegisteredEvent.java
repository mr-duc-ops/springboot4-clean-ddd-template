package com.springboot.domain.events;

import com.springboot.domain.base.DomainEvent;
import java.time.LocalDateTime;

/**
 * Domain Event fired when a new user is registered.
 */
public record UserRegisteredEvent(
    Long userId,
    String username,
    String email,
    LocalDateTime occurredAt
) implements DomainEvent {
    public static UserRegisteredEvent now(Long userId, String username, String email) {
        return new UserRegisteredEvent(userId, username, email, LocalDateTime.now());
    }
}
