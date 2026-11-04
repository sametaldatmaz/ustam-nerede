package com.ustamnerede.backend.exception;

import java.time.Instant;
import java.util.Map;

/** Tüm hata yanıtlarının ortak JSON biçimi. */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(status, error, message, path, Instant.now(), Map.of());
    }
}
