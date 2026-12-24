package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.OdemeTuru;

import java.math.BigDecimal;

public record OdemeBaslatmaCevabi(Long bookingId, OdemeTuru type, BigDecimal amount,
                                    String checkoutFormContent, String paymentPageUrl) {
}
