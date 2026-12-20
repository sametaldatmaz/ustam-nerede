package com.ustamnerede.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Hesap silme onayı: yanlışlıkla veya çalınmış oturumla silmeyi önlemek için şifre istenir. */
public record AccountDeleteRequest(
        @NotBlank(message = "Hesabınızı silmek için şifrenizi girin.")
        String password) {

    @Override
    public String toString() {
        return "AccountDeleteRequest[***]";
    }
}
