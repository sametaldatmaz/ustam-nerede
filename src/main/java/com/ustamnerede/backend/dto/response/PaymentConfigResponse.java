package com.ustamnerede.backend.dto.response;

import java.math.BigDecimal;

public record PaymentConfigResponse(boolean enabled, BigDecimal depositAmount, int approvalHours) {
}
