package com.ustamnerede.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record UstaCevabi(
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
        List<KategoriOzeti> categories) {
}
