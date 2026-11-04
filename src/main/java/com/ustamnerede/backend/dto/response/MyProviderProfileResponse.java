package com.ustamnerede.backend.dto.response;

/** Ustanın kendi profili: herkese açık bilgiler + onay durumu. */
public record MyProviderProfileResponse(ProviderResponse profile, boolean approved) {
}
