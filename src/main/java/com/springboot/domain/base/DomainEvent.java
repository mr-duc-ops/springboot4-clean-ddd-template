package com.springboot.domain.base;

import java.time.LocalDateTime;

/**
 * Base interface for all Domain Events.
 * Domain events represent something that happened in the past within the domain.
 */
public interface DomainEvent {
    LocalDateTime occurredAt();
}
