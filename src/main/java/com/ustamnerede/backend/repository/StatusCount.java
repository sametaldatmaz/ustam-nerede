package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.enums.BookingStatus;

public record StatusCount(BookingStatus status, Long count) {
}
