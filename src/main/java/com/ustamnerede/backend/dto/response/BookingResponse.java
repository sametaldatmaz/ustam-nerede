package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.BookingStatus;

import java.time.LocalDateTime;

/**
 * Randevu. Telefon numaraları ve açık adres yalnızca randevu onaylandıktan sonra
 * karşı tarafa gösterilir (null döner); bekleyen talepte usta yalnızca il/ilçeyi görür.
 */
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
        boolean reviewed) {

    public record Party(Long id, String fullName, String headline, String photoUrl, String phone) {
    }

    public record Address(String city, String district, String addressLine) {
    }
}
