package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.RandevuDurumu;

import java.util.Map;

public record AdminOzetCevabi(
        long totalUsers,
        long customers,
        long providers,
        long pendingProviders,
        long totalBookings,
        Map<RandevuDurumu, Long> bookingsByStatus,
        long activeCategories,
        long reviews) {
}
