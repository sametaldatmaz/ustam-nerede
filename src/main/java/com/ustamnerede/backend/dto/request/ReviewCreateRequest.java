package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewCreateRequest(
        @NotNull(message = "Randevu seçilmedi.")
        Long bookingId,

        @NotNull(message = "Puan verin.") @Min(value = 1, message = "Puan 1 ile 5 arasında olmalı.")
        @Max(value = 5, message = "Puan 1 ile 5 arasında olmalı.")
        Integer rating,

        @Size(max = 1000, message = "Yorum en fazla 1000 karakter olabilir.")
        String comment) {
}
