package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.LoginRequest;
import com.ustamnerede.backend.dto.request.RegisterRequest;
import com.ustamnerede.backend.dto.response.AuthResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/api/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Oturumdaki kullanıcı; web uygulaması sayfa yenilendiğinde oturumu bununla doğrular. */
    @GetMapping("/api/users/me")
    public UserResponse me() {
        return authService.me();
    }
}
