package com.example.chatbotbackend.auth;

import com.example.chatbotbackend.auth.AuthDtos.AuthResponse;
import com.example.chatbotbackend.auth.AuthDtos.LoginRequest;
import com.example.chatbotbackend.auth.AuthDtos.RegisterRequest;
import com.example.chatbotbackend.auth.AuthDtos.UserResponse;
import com.example.chatbotbackend.common.CurrentUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@CurrentUser UUID userId) {
        return authService.currentUser(userId);
    }
}
