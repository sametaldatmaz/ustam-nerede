package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiException;

import java.util.Locale;

/** Kullanıcı girdilerini veritabanına yazmadan önce tek biçime getirir. */
public final class InputNormalizer {

    private InputNormalizer() {
    }

    /** E-postalar küçük harfe çevrilir; "Ali@X.com" ile "ali@x.com" aynı hesaptır. */
    public static String email(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Telefonu "05XXXXXXXXX" biçimine getirir. Boşsa null döner.
     * Kabul edilen girişler: 05XX..., 5XX..., +905XX..., 905XX... (boşluk/tire/parantez serbest).
     */
    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String digits = value.replaceAll("[\\s()+-]", "");
        if (digits.startsWith("90") && digits.length() == 12) {
            digits = "0" + digits.substring(2);
        } else if (digits.startsWith("5") && digits.length() == 10) {
            digits = "0" + digits;
        }
        if (!digits.matches("05\\d{9}")) {
            throw ApiException.badRequest("phone", "Telefonu 05XX XXX XX XX biçiminde girin.");
        }
        return digits;
    }

    /** Baştaki/sondaki boşlukları siler; boş metni null yapar. */
    public static String text(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
