package com.example.chatbotbackend.auth;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
        @NotBlank String email,
        @NotBlank String username,
        @NotBlank String password
    ) {
    }

    public record LoginRequest(
        @NotBlank String account,
        @NotBlank String password
    ) {
    }

    public record UserResponse(
        String id,
        String email,
        String username
    ) {
    }

    public record AuthResponse(
        String token,
        UserResponse user
    ) {
    }
}
