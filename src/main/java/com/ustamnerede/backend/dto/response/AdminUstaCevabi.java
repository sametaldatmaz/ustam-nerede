package com.ustamnerede.backend.dto.response;

import java.time.LocalDateTime;

public record AdminUstaCevabi(
        UstaCevabi profile,
        Long userId,
        String email,
        String phone,
        boolean approved,
        boolean enabled,
        LocalDateTime createdAt) {
}
