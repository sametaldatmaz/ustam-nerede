package com.ustamnerede.backend.entity.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Randevu yaşam döngüsü:
 * PENDING -> CONFIRMED -> COMPLETED
 * PENDING -> REJECTED (usta)
 * PENDING / CONFIRMED -> CANCELLED (müşteri)
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    COMPLETED,
    CANCELLED;

    /** Ustanın takviminde yer kaplayan durumlar (çakışma kontrolünde kullanılır). */
    public static final Set<BookingStatus> ACTIVE = EnumSet.of(PENDING, CONFIRMED);

    public boolean canTransitionTo(BookingStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == REJECTED || target == CANCELLED;
            case CONFIRMED -> target == COMPLETED || target == CANCELLED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
    }
}
