package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationRejectRequest(
        @NotBlank(message = "Ret sebebini yazın.") @Size(max = 500, message = "Ret sebebi en fazla 500 karakter olabilir.")
        String reason) {
}
