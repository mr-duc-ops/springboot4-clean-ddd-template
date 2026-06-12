package com.springboot.application.usecases.auth.dto;

import com.springboot.domain.entities.User;

public record RegisterUserResponse(
    Long userId,
    String username,
    String email
) {
    public static RegisterUserResponse from(User user) {
        return new RegisterUserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
