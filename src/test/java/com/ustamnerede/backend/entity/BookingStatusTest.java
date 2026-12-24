package com.ustamnerede.backend.entity;

import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import org.junit.jupiter.api.Test;

import static com.ustamnerede.backend.entity.enums.RandevuDurumu.CANCELLED;
import static com.ustamnerede.backend.entity.enums.RandevuDurumu.COMPLETED;
import static com.ustamnerede.backend.entity.enums.RandevuDurumu.CONFIRMED;
import static com.ustamnerede.backend.entity.enums.RandevuDurumu.PENDING;
import static com.ustamnerede.backend.entity.enums.RandevuDurumu.REJECTED;
import static org.assertj.core.api.Assertions.assertThat;

class BookingStatusTest {

    @Test
    void allowedTransitions() {
        assertThat(PENDING.gecebilirMi(CONFIRMED)).isTrue();
        assertThat(PENDING.gecebilirMi(REJECTED)).isTrue();
        assertThat(PENDING.gecebilirMi(CANCELLED)).isTrue();
        assertThat(CONFIRMED.gecebilirMi(COMPLETED)).isTrue();
        assertThat(CONFIRMED.gecebilirMi(CANCELLED)).isTrue();
    }

    @Test
    void forbiddenTransitions() {
        assertThat(PENDING.gecebilirMi(COMPLETED)).isFalse();
        assertThat(CONFIRMED.gecebilirMi(REJECTED)).isFalse();
        for (RandevuDurumu finalStatus : new RandevuDurumu[]{REJECTED, COMPLETED, CANCELLED}) {
            for (RandevuDurumu hedefDurum : RandevuDurumu.values()) {
                assertThat(finalStatus.gecebilirMi(hedefDurum)).as("%s -> %s", finalStatus, hedefDurum).isFalse();
            }
        }
    }
}
