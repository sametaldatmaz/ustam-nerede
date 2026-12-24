package com.ustamnerede.backend.entity.enums;

import java.util.EnumSet;
import java.util.Set;

public enum RandevuDurumu {
    PENDING,
    CONFIRMED,
    REJECTED,
    COMPLETED,
    CANCELLED;

    public static final Set<RandevuDurumu> ACTIVE = EnumSet.of(PENDING, CONFIRMED);

    public boolean gecebilirMi(RandevuDurumu hedefDurum) {
        return switch (this) {
            case PENDING -> hedefDurum == CONFIRMED || hedefDurum == REJECTED || hedefDurum == CANCELLED;
            case CONFIRMED -> hedefDurum == COMPLETED || hedefDurum == CANCELLED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
    }
}
