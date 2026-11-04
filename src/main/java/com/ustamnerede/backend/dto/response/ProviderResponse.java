package com.ustamnerede.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Herkese açık usta profili. E-posta, telefon ve açık adres içermez. */
public record ProviderResponse(
        Long id,
        String firstName,
        String lastName,
        String headline,
        String photoUrl,
        String bio,
        String city,
        String district,
        Integer experienceYears,
        BigDecimal averageRating,
        int reviewCount,
        boolean available,
        List<CategorySummary> categories) {
}
