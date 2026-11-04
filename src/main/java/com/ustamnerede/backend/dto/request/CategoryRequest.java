package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Yönetici kategori ekleme/güncelleme isteği. active verilmezse kategori aktif kalır. */
public record CategoryRequest(
        @NotBlank(message = "Kategori adı gerekli.") @Size(max = 60, message = "Kategori adı en fazla 60 karakter olabilir.")
        String name,

        @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
        String description,

        @Size(max = 255, message = "İkon adresi en fazla 255 karakter olabilir.")
        String iconUrl,

        Boolean active) {
}
