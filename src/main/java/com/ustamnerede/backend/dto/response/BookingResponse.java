package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.List;

import com.ustamnerede.backend.entity.enums.BookingStatus;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        BookingStatus status,
        LocalDateTime scheduledAt,
        String description,
        String cancelReason,
        LocalDateTime createdAt,
        LocalDateTime cancelledAt,
        LocalDateTime completedAt,
        CategorySummary category,
        Party provider,
        Party customer,
        Address address,
        boolean reviewed,
        PaymentInfo payment) {

    public record Party(Long id, String fullName, String headline, String photoUrl, String phone) {
    }

    public record Address(String city, String district, String addressLine) {
    }

    public record PaymentInfo(PaymentStatus status, BigDecimal depositAmount, BigDecimal totalAmount,
                              BigDecimal remainingAmount, List<PriceItem> items, LocalDateTime chargeDueAt,
                              LocalDateTime paidAt, String note, boolean cardSaved) {
    }

    public record PriceItem(String description, BigDecimal amount) {
    }
}
