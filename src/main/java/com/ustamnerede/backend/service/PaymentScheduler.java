package com.ustamnerede.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentScheduler {

    private final PaymentService paymentService;

    @Scheduled(fixedDelayString = "${app.payment.auto-charge-check:PT5M}", initialDelayString = "PT1M")
    public void chargeDueBookings() {
        if (!paymentService.enabled()) {
            return;
        }
        for (Long bookingId : paymentService.dueBookingIds()) {
            try {
                paymentService.autoChargeIfDue(bookingId);
            } catch (RuntimeException e) {
                log.error("Otomatik tahsilat hatası: randevu {}", bookingId, e);
            }
        }
    }
}
