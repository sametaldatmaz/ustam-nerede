package com.ustamnerede.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** application.yml içindeki "app.*" ayarları. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Booking booking, Admin admin) {

    public record Jwt(String secret, Duration expiration) {
    }

    public record Booking(int slotHours, int maxDaysAhead) {
    }

    public record Admin(String email, String password) {
    }
}
