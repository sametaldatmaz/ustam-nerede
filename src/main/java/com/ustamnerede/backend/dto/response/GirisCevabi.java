package com.ustamnerede.backend.dto.response;

import java.time.Instant;

public record GirisCevabi(String token, String tokenType, Instant expiresAt, KullaniciCevabi user) {

    public static GirisCevabi bearer(String token, Instant expiresAt, KullaniciCevabi kullanici) {
        return new GirisCevabi(token, "Bearer", expiresAt, kullanici);
    }
}
