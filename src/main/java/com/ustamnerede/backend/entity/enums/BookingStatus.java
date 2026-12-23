package com.ustamnerede.backend.entity.enums;

import java.util.EnumSet;
import java.util.Set;

public enum BookingStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    COMPLETED,
    CANCELLED;

    public static final Set<BookingStatus> ACTIVE = EnumSet.of(PENDING, CONFIRMED);

    public boolean canTransitionTo(BookingStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == REJECTED || target == CANCELLED;
            case CONFIRMED -> target == COMPLETED || target == CANCELLED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
    }
}
