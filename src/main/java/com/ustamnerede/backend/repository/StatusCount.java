package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.enums.BookingStatus;

/** BookingRepository#countByStatus sorgusunun sonuç projeksiyonu. */
public record StatusCount(BookingStatus status, Long count) {
}
