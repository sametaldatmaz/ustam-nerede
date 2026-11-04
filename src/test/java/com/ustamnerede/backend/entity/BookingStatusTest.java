package com.ustamnerede.backend.entity;

import com.ustamnerede.backend.entity.enums.BookingStatus;
import org.junit.jupiter.api.Test;

import static com.ustamnerede.backend.entity.enums.BookingStatus.CANCELLED;
import static com.ustamnerede.backend.entity.enums.BookingStatus.COMPLETED;
import static com.ustamnerede.backend.entity.enums.BookingStatus.CONFIRMED;
import static com.ustamnerede.backend.entity.enums.BookingStatus.PENDING;
import static com.ustamnerede.backend.entity.enums.BookingStatus.REJECTED;
import static org.assertj.core.api.Assertions.assertThat;

class BookingStatusTest {

    @Test
    void allowedTransitions() {
        assertThat(PENDING.canTransitionTo(CONFIRMED)).isTrue();
        assertThat(PENDING.canTransitionTo(REJECTED)).isTrue();
        assertThat(PENDING.canTransitionTo(CANCELLED)).isTrue();
        assertThat(CONFIRMED.canTransitionTo(COMPLETED)).isTrue();
        assertThat(CONFIRMED.canTransitionTo(CANCELLED)).isTrue();
    }

    @Test
    void forbiddenTransitions() {
        assertThat(PENDING.canTransitionTo(COMPLETED)).isFalse();
        assertThat(CONFIRMED.canTransitionTo(REJECTED)).isFalse();
        for (BookingStatus finalStatus : new BookingStatus[]{REJECTED, COMPLETED, CANCELLED}) {
            for (BookingStatus target : BookingStatus.values()) {
                assertThat(finalStatus.canTransitionTo(target)).as("%s -> %s", finalStatus, target).isFalse();
            }
        }
    }
}
