package com.ustamnerede.backend.dto.request;

import com.ustamnerede.backend.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Kayıt isteği. role yalnızca CUSTOMER veya PROVIDER olabilir (ADMIN servis katmanında reddedilir).
 * PROVIDER için city zorunludur; usta profili bu bilgiyle, onaysız olarak oluşturulur.
 */
public record RegisterRequest(
        @NotBlank(message = "Ad gerekli.") @Size(min = 2, max = 50, message = "Ad 2-50 karakter olmalı.")
        String firstName,

        @NotBlank(message = "Soyad gerekli.") @Size(min = 2, max = 50, message = "Soyad 2-50 karakter olmalı.")
        String lastName,

        @NotBlank(message = "E-posta gerekli.") @Email(message = "Geçerli bir e-posta adresi girin.")
        @Size(max = 120, message = "E-posta en fazla 120 karakter olabilir.")
        String email,

        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir.")
        String phone,

        @NotBlank(message = "Şifre gerekli.")
        @Size(min = 8, max = 72, message = "Şifre 8-72 karakter olmalı.")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "Şifre en az bir harf ve bir rakam içermeli.")
        String password,

        @NotNull(message = "Hesap türünü seçin.")
        Role role,

        @Size(max = 60, message = "İl en fazla 60 karakter olabilir.")
        String city,

        @Size(max = 60, message = "İlçe en fazla 60 karakter olabilir.")
        String district) {

    @Override
    public String toString() {
        // Şifre loglara düşmesin.
        return "RegisterRequest[email=%s, role=%s]".formatted(email, role);
    }
}
