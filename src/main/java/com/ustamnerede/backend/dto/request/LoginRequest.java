package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "E-posta gerekli.") @Email(message = "Geçerli bir e-posta adresi girin.")
        String email,

        @NotBlank(message = "Şifre gerekli.")
        String password) {

    @Override
    public String toString() {
        return "LoginRequest[email=%s]".formatted(email);
    }
}
