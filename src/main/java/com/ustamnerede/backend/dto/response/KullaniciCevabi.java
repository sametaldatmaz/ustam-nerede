package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.Rol;

import java.time.LocalDateTime;

public record KullaniciCevabi(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Rol role,
        boolean enabled,
        LocalDateTime createdAt,
        Long providerProfileId) {
}
