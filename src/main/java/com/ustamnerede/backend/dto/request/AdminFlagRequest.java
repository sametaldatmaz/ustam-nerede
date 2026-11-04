package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotNull;

/** Yöneticinin aç/kapa işlemleri: kullanıcıyı etkinleştirme, ustayı onaylama. */
public record AdminFlagRequest(
        @NotNull(message = "Değer gerekli.")
        Boolean value) {
}
