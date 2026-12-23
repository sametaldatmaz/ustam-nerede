package com.ustamnerede.backend.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long bookingId, int rating, String comment, String customerName, LocalDateTime createdAt) {
}
