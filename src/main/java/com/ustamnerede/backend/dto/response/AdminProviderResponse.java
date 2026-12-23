package com.ustamnerede.backend.dto.response;

import java.time.LocalDateTime;

public record AdminProviderResponse(
        ProviderResponse profile,
        Long userId,
        String email,
        String phone,
        boolean approved,
        boolean enabled,
        LocalDateTime createdAt) {
}
