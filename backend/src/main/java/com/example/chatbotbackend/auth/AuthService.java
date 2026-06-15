package com.example.chatbotbackend.auth;

import com.example.chatbotbackend.auth.AuthDtos.AuthResponse;
import com.example.chatbotbackend.auth.AuthDtos.LoginRequest;
import com.example.chatbotbackend.auth.AuthDtos.RegisterRequest;
import com.example.chatbotbackend.auth.AuthDtos.UserResponse;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailOrUsername(request.email(), request.username())) {
            throw new IllegalArgumentException("Account already exists");
        }
        UserAccount user = users.save(new UserAccount(
            request.email(),
            request.username(),
            passwordEncoder.encode(request.password())
        ));
        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount user = users.findByEmailOrUsername(request.account(), request.account())
            .orElseThrow(() -> new IllegalArgumentException("Invalid account or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid account or password");
        }
        return toAuthResponse(user);
    }

    public UserResponse currentUser(UUID userId) {
        return users.findById(userId)
            .map(this::toUserResponse)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private AuthResponse toAuthResponse(UserAccount user) {
        return new AuthResponse(tokenService.createToken(user.getId()), toUserResponse(user));
    }

    private UserResponse toUserResponse(UserAccount user) {
        return new UserResponse(user.getId().toString(), user.getEmail(), user.getUsername());
    }
}
