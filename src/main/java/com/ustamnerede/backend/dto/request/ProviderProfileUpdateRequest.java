package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Ustanın kendi profilini güncellemesi. Fiyat alanı yoktur (teklif sistemi yok). */
public record ProviderProfileUpdateRequest(
        @Size(max = 80, message = "Uzmanlık başlığı en fazla 80 karakter olabilir.")
        String headline,

        @Size(max = 500, message = "Fotoğraf adresi en fazla 500 karakter olabilir.")
        String photoUrl,

        @Size(max = 2000, message = "Tanıtım yazısı en fazla 2000 karakter olabilir.")
        String bio,

        @Min(value = 0, message = "Deneyim negatif olamaz.") @Max(value = 80, message = "Deneyim en fazla 80 yıl olabilir.")
        Integer experienceYears,

        @NotBlank(message = "Hizmet verdiğiniz ili girin.") @Size(max = 60, message = "İl en fazla 60 karakter olabilir.")
        String city,

        @Size(max = 60, message = "İlçe en fazla 60 karakter olabilir.")
        String district,

        @NotNull(message = "Müsaitlik durumunu belirtin.")
        Boolean available,

        @NotNull(message = "En az bir hizmet kategorisi seçin.")
        @Size(min = 1, max = 10, message = "1 ile 10 arasında kategori seçin.")
        Set<Long> categoryIds) {
}
