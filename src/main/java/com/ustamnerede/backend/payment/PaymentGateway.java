package com.ustamnerede.backend.payment;

import java.math.BigDecimal;

/**
 * Ödeme sağlayıcısıyla konuşan tek katman. Gerçek uygulaması {@link IyzicoPaymentGateway};
 * testlerde sahte bir uygulama kullanılır, böylece iş kuralları iyzico'ya bağlanmadan denenebilir.
 */
public interface PaymentGateway {

    /** iyzico ödeme formunu (Checkout Form) başlatır. */
    CheckoutSession startCheckout(PaymentOrder order, String callbackUrl);

    /** Ödeme formu tamamlandıktan sonra sonucu token ile sorgular. */
    CheckoutResult retrieveCheckout(String token, String conversationId);

    /** iyzico'da saklanan karttan (cardUserKey + cardToken) 3D Secure'suz çekim yapar. */
    ChargeResult chargeSavedCard(PaymentOrder order, String cardUserKey, String cardToken);

    /** Başarılı bir ödemeyi tamamen iade eder (iptal). */
    ChargeResult refund(String iyzicoPaymentId, String clientIp);

    /** Ödeme isteği: kim, ne kadar, hangi randevu için. */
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
