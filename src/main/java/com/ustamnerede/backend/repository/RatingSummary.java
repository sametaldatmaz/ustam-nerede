package com.ustamnerede.backend.repository;

/** ReviewRepository#summarizeByProviderId sorgusunun sonuç projeksiyonu. */
public record RatingSummary(Double average, Long count) {
}
