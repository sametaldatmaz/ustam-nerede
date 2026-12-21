package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.PaymentType;

import java.math.BigDecimal;

/**
 * iyzico ödeme formu. Web sitesi checkoutFormContent'i sayfaya gömer (ders sunumundaki odeme.html gibi);
 * mobil uygulama paymentPageUrl'i tarayıcıda açar.
 */
public record CheckoutStartResponse(Long bookingId, PaymentType type, BigDecimal amount,
                                    String checkoutFormContent, String paymentPageUrl) {
}
