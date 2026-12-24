package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.Size;

public record RandevuIptalIstegi(
        @Size(max = 255, message = "İptal nedeni en fazla 255 karakter olabilir.")
        String reason) {
}
