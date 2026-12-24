package com.ustamnerede.backend.exception;

import java.time.Instant;
import java.util.Map;

public record HataCevabi(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors) {

    public static HataCevabi of(int durum, String error, String mesaj, String path) {
        return new HataCevabi(durum, error, mesaj, path, Instant.now(), Map.of());
    }
}
