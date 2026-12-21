package com.ustamnerede.backend.dto.response;

import java.math.BigDecimal;

/** İstemcilerin ödeme ekranlarını gösterip göstermeyeceği ve kapora / onay süresi bilgisi. */
public record PaymentConfigResponse(boolean enabled, BigDecimal depositAmount, int approvalHours) {
}
