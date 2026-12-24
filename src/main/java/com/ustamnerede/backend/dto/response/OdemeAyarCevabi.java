package com.ustamnerede.backend.dto.response;

import java.math.BigDecimal;

public record OdemeAyarCevabi(boolean enabled, BigDecimal depositAmount, int approvalHours) {
}
