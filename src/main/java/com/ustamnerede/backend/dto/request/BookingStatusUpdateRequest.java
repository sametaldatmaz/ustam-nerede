package com.ustamnerede.backend.dto.request;

import com.ustamnerede.backend.entity.enums.BookingStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BookingStatusUpdateRequest(
        @NotNull(message = "Yeni durumu seçin.")
        BookingStatus status,

        @Size(max = 255, message = "Not en fazla 255 karakter olabilir.")
        String reason,

        @Valid
        @Size(max = 20, message = "En fazla 20 ücret kalemi girilebilir.")
        List<PriceItemRequest> items) {
}
