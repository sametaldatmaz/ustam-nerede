package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HesapGuncellemeIstegi(
        @NotBlank(message = "Ad gerekli.") @Size(min = 2, max = 50, message = "Ad 2-50 karakter olmalı.")
        String firstName,

        @NotBlank(message = "Soyad gerekli.") @Size(min = 2, max = 50, message = "Soyad 2-50 karakter olmalı.")
        String lastName,

        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir.")
        String phone) {
}
