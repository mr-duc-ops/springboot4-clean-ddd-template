package com.springboot.application.usecases.auth.dto;

public record RegisterUserRequest(
    String username,
    String password,
    String email,
    String ip,
    String userAgent
) {}
