package com.ustamnerede.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Booking booking, Admin admin, Payment payment) {

    public record Jwt(String secret, Duration expiration) {
    }

    public record Booking(int slotHours, int maxDaysAhead) {
    }

    public record Admin(String email, String password) {
    }

    /**
     * iyzico ödeme ayarları. Anahtarlar boşsa ödeme altyapısı kapalıdır ve randevular eskisi gibi ödemesiz çalışır.
     *
     * @param publicUrl     sitenin dışarıdan erişilen adresi (iyzico ödeme sonrası buraya döner); boşsa istekten bulunur
     * @param approvalHours usta ücreti girdikten sonra müşterinin onay/itiraz süresi; dolunca kayıtlı karttan çekilir
     */
    public record Payment(String apiKey, String secretKey, String baseUrl, BigDecimal depositAmount,
                          int approvalHours, String publicUrl) {

        public boolean enabled() {
            return apiKey != null && !apiKey.isBlank() && secretKey != null && !secretKey.isBlank();
        }
    }
}
