package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ProviderApplicationRequest(
        @NotBlank(message = "İşletme adını girin.") @Size(max = 120, message = "İşletme adı en fazla 120 karakter olabilir.")
        String businessName,

        @NotBlank(message = "İşletme adresini girin.") @Size(max = 255, message = "İşletme adresi en fazla 255 karakter olabilir.")
        String businessAddress,

        @Pattern(regexp = "\\d{10}", message = "Vergi numarası 10 rakam olmalı.")
        String taxNumber,

        @Min(value = 0, message = "Deneyim negatif olamaz.") @Max(value = 80, message = "Deneyim en fazla 80 yıl olabilir.")
        Integer experienceYears,

        @NotNull(message = "En az bir hizmet seçin.")
        @Size(min = 1, max = 10, message = "1 ile 10 arasında hizmet seçin.")
        Set<Long> categoryIds) {
}
