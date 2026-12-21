package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Müşterinin ustanın girdiği ücrete itirazı. */
public record PaymentDisputeRequest(
        @NotBlank(message = "İtiraz gerekçesini yazın.")
        @Size(min = 5, max = 500, message = "Gerekçe 5-500 karakter olmalı.")
        String reason) {
}
