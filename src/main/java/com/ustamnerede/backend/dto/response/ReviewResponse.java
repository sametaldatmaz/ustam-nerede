package com.ustamnerede.backend.dto.response;

import java.time.LocalDateTime;

/** Değerlendirme. Yorum yapan kişi gizlilik için kısaltılmış adla gösterilir ("Ahmet Y."). */
public record ReviewResponse(Long id, Long bookingId, int rating, String comment, String customerName, LocalDateTime createdAt) {
}
