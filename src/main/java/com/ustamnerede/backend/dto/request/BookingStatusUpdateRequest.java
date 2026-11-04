package com.ustamnerede.backend.dto.request;

import com.ustamnerede.backend.entity.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Ustanın randevu durumunu güncellemesi: CONFIRMED, REJECTED veya COMPLETED. */
public record BookingStatusUpdateRequest(
        @NotNull(message = "Yeni durumu seçin.")
        BookingStatus status,

        @Size(max = 255, message = "Not en fazla 255 karakter olabilir.")
        String reason) {
}
