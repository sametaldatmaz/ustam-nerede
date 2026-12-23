package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.PaymentType;

import java.math.BigDecimal;

public record CheckoutStartResponse(Long bookingId, PaymentType type, BigDecimal amount,
                                    String checkoutFormContent, String paymentPageUrl) {
}
