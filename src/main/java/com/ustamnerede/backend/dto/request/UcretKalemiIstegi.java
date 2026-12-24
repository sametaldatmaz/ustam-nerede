package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UcretKalemiIstegi(
        @NotBlank(message = "Kalem açıklamasını girin.")
        @Size(min = 2, max = 150, message = "Kalem açıklaması 2-150 karakter olmalı.")
        String description,

        @NotNull(message = "Kalem tutarını girin.")
        @DecimalMin(value = "1.00", message = "Kalem tutarı en az 1 TL olmalı.")
        @DecimalMax(value = "100000.00", message = "Kalem tutarı en fazla 100.000 TL olabilir.")
        @Digits(integer = 6, fraction = 2, message = "Tutar en fazla iki ondalık basamak içerebilir.")
        BigDecimal amount) {
}
