package com.ustamnerede.backend.payment;

import java.math.BigDecimal;

public interface OdemeSaglayici {

    CheckoutSession odemeFormuBaslat(PaymentOrder siparis, String callbackUrl);

    CheckoutResult odemeSonucuSor(String token, String conversationId);

    ChargeResult kayitliKarttanCek(PaymentOrder siparis, String cardUserKey, String cardToken);

    ChargeResult iadeEt(String iyzicoPaymentId, String clientIp);

    record PaymentOrder(String conversationId, String basketId, BigDecimal amount, String itemName,
                        Buyer buyer, String clientIp, String cardUserKey) {
    }

    record Buyer(Long id, String firstName, String lastName, String email, String phone,
                 String city, String district, String addressLine) {
    }

    record CheckoutSession(boolean success, String token, String checkoutFormContent, String paymentPageUrl,
                           String errorMessage) {
    }

    record CheckoutResult(boolean success, String conversationId, String basketId, BigDecimal paidPrice,
                          String paymentId, String cardUserKey, String cardToken, String errorMessage) {
    }

    record ChargeResult(boolean success, String paymentId, String errorMessage) {
    }
}
