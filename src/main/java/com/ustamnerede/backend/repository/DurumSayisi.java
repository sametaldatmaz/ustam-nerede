package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.enums.RandevuDurumu;

public record DurumSayisi(RandevuDurumu status, Long count) {
}
