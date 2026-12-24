package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.OdemeDurumu;
import java.math.BigDecimal;
import java.util.List;

import com.ustamnerede.backend.entity.enums.RandevuDurumu;

import java.time.LocalDateTime;

public record RandevuCevabi(
        Long id,
        RandevuDurumu status,
        LocalDateTime scheduledAt,
        String description,
        String cancelReason,
        LocalDateTime createdAt,
        LocalDateTime cancelledAt,
        LocalDateTime completedAt,
        KategoriOzeti category,
        Party provider,
        Party customer,
        Address address,
        boolean reviewed,
        PaymentInfo payment) {

    public record Party(Long id, String fullName, String headline, String photoUrl, String phone) {
    }

    public record Address(String city, String district, String addressLine) {
    }

    public record PaymentInfo(OdemeDurumu status, BigDecimal depositAmount, BigDecimal totalAmount,
                              BigDecimal remainingAmount, List<PriceItem> items, LocalDateTime chargeDueAt,
                              LocalDateTime paidAt, String note, boolean cardSaved) {
    }

    public record PriceItem(String description, BigDecimal amount) {
    }
}
