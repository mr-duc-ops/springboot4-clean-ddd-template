package com.springboot.infrastructure.security;

import com.springboot.domain.services.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Infrastructure implementation of PasswordHasher using Spring Security's PasswordEncoder.
 */
@Component
@RequiredArgsConstructor
public class SpringSecurityPasswordHasher implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    @Override
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hashedWith) {
        return passwordEncoder.matches(rawPassword, hashedWith);
    }
}
