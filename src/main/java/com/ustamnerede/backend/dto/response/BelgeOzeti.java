package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.BelgeTuru;

import java.time.LocalDateTime;

public record BelgeOzeti(BelgeTuru type, String contentType, LocalDateTime uploadedAt) {
}
