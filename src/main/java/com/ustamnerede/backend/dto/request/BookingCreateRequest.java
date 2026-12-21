package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Randevu talebi. Müşteri bilgisi gövdede değil, oturumdan (JWT) alınır.
 * Adres alanları müşterinin adres kaydına yazılır ve randevuya anlık görüntü olarak kopyalanır.
 */
public record BookingCreateRequest(
        @NotNull(message = "Usta seçilmedi.")
        Long providerId,

        @NotNull(message = "Hizmet kategorisini seçin.")
        Long categoryId,

        @NotNull(message = "Tarih ve saat seçin.")
        LocalDateTime scheduledAt,

        @NotBlank(message = "İl seçin.") @Size(max = 60, message = "İl en fazla 60 karakter olabilir.")
        String city,

        @NotBlank(message = "İlçe girin.") @Size(max = 60, message = "İlçe en fazla 60 karakter olabilir.")
        String district,

        @NotBlank(message = "Açık adresi girin.") @Size(max = 255, message = "Adres en fazla 255 karakter olabilir.")
        String addressLine,

        @NotBlank(message = "Yapılacak işi kısaca anlatın.") @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir.")
        String description,

        /** Ödeme açıkken zorunlu: kapora ve "itiraz edilmezse kayıtlı karttan tahsil" koşulunun kabulü. */
        Boolean paymentTermsAccepted) {
}
