package com.springboot.application.usecases.auth.impl;

import com.springboot.application.usecases.auth.RegisterUserUseCase;
import com.springboot.application.usecases.auth.dto.RegisterUserRequest;
import com.springboot.application.usecases.auth.dto.RegisterUserResponse;
import com.springboot.configurations.exceptions.AppException;
import com.springboot.configurations.exceptions.ErrorCode;
import com.springboot.domain.entities.User;
import com.springboot.domain.events.UserRegisteredEvent;
import com.springboot.domain.repositories.UserRepository;
import com.springboot.domain.services.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegisterUserUseCaseImpl implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public RegisterUserResponse register(RegisterUserRequest request) {
        // 1. Hash password via Domain Service
        String hashedPassword = passwordHasher.hash(request.password());

        // 2. Create User entity using Domain Factory Method
        User newUser = User.create(
                request.username(),
                hashedPassword,
                request.email(),
                request.ip(),
                request.userAgent()
        );

        // 3. Save to database directly to prevent Race Condition
        // Rely on DB unique index (DataIntegrityViolationException is translated to clean AppExceptions)
        User savedUser;
        try {
            savedUser = userRepository.save(newUser);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            String message = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
            if (message.contains("email")) {
                throw new AppException(ErrorCode.USER_EMAIL_TAKEN, "Email is already registered: " + request.email());
            } else {
                throw new AppException(ErrorCode.USER_USERNAME_TAKEN, "Username is already taken: " + request.username());
            }
        }

        // 4. Record Domain Event
        savedUser.addEvent(UserRegisteredEvent.now(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail()));

        // 5. Return response using mapping factory
        return RegisterUserResponse.from(savedUser);
    }
}
