package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.AccountDeleteRequest;
import com.ustamnerede.backend.dto.request.AccountUpdateRequest;
import com.ustamnerede.backend.dto.request.LoginRequest;
import com.ustamnerede.backend.dto.request.RegisterRequest;
import com.ustamnerede.backend.dto.response.AuthResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.service.AccountService;
import com.ustamnerede.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccountService accountService;

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/api/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/api/users/me")
    public UserResponse me() {
        return authService.me();
    }

    @PutMapping("/api/users/me")
    public UserResponse updateMe(@Valid @RequestBody AccountUpdateRequest request) {
        return authService.updateMe(request);
    }

    @DeleteMapping("/api/users/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(@Valid @RequestBody AccountDeleteRequest request) {
        accountService.deleteMine(request);
    }
}
