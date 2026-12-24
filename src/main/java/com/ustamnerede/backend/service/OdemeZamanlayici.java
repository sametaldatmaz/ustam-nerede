package com.ustamnerede.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OdemeZamanlayici {

    private final OdemeService odemeService;

    @Scheduled(fixedDelayString = "${app.payment.auto-charge-check:PT5M}", initialDelayString = "PT1M")
    public void suresiDolanlariTahsilEt() {
        if (!odemeService.odemeAcikMi()) {
            return;
        }
        for (Long randevuId : odemeService.suresiDolanRandevular()) {
            try {
                odemeService.suresiDolduysaTahsilEt(randevuId);
            } catch (RuntimeException e) {
                log.error("Otomatik tahsilat hatası: randevu {}", randevuId, e);
            }
        }
    }
}
