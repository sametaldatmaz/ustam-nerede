package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiHatasi;

import java.util.Locale;

public final class GirdiDuzenleyici {

    private GirdiDuzenleyici() {
    }

    public static String epostaDuzenle(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public static String telefonDuzenle(String value) {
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
            throw ApiHatasi.gecersizIstek("phone", "Telefonu 05XX XXX XX XX biçiminde girin.");
        }
        return digits;
    }

    public static String metinDuzenle(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
