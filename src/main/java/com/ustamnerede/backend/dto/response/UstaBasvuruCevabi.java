package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.BasvuruDurumu;

import java.time.LocalDateTime;
import java.util.List;

public record UstaBasvuruCevabi(
        BasvuruDurumu status,
        String businessName,
        String businessAddress,
        String taxNumber,
        String reviewNote,
        LocalDateTime submittedAt,
        List<BelgeOzeti> documents) {
}
