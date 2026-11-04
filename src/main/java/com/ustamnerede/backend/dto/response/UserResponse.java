package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.Role;

import java.time.LocalDateTime;

/** Kullanıcı bilgisi. Şifre hash'i hiçbir yanıtta yer almaz. providerProfileId yalnızca ustalarda doludur. */
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        boolean enabled,
        LocalDateTime createdAt,
        Long providerProfileId) {
}
