package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.BookingStatus;

import java.util.Map;

public record AdminStatsResponse(
        long totalUsers,
        long customers,
        long providers,
        long pendingProviders,
        long totalBookings,
        Map<BookingStatus, Long> bookingsByStatus,
        long activeCategories,
        long reviews) {
}
