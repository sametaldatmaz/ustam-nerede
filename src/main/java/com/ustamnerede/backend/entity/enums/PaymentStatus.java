package com.ustamnerede.backend.entity.enums;

/**
 * Randevunun ödeme durumu (randevu durumundan ayrıdır):
 * DEPOSIT_PENDING -> DEPOSIT_PAID -> (usta ücreti girer) AWAITING_APPROVAL -> PAID
 * AWAITING_APPROVAL -> DISPUTED (müşteri itiraz) -> yönetici karar verir -> PAID / CHARGE_FAILED
 * AWAITING_APPROVAL -> CHARGE_FAILED (kayıtlı karttan çekilemedi) -> müşteri formla öder -> PAID
 * DEPOSIT_PAID -> REFUNDED (randevu reddedildi / iptal edildi, kapora iade)
 */
public enum PaymentStatus {
    /** Ödeme altyapısı kapalıyken oluşturulan randevu; ödeme beklenmez. */
    NOT_REQUIRED,
    DEPOSIT_PENDING,
    DEPOSIT_PAID,
    AWAITING_APPROVAL,
    DISPUTED,
    PAID,
    CHARGE_FAILED,
    REFUNDED
}
