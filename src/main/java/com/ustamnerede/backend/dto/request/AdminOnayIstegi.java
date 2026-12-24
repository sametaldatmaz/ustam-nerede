package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record AdminOnayIstegi(
        @NotNull(message = "Değer gerekli.")
        Boolean value) {
}
