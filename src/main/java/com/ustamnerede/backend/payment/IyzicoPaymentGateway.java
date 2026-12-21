package com.ustamnerede.backend.payment;

import com.iyzipay.Options;
import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.BasketItemType;
import com.iyzipay.model.Cancel;
import com.iyzipay.model.CheckoutForm;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.model.Currency;
import com.iyzipay.model.Locale;
import com.iyzipay.model.Payment;
import com.iyzipay.model.PaymentCard;
import com.iyzipay.model.PaymentChannel;
import com.iyzipay.model.PaymentGroup;
import com.iyzipay.model.Status;
import com.iyzipay.request.CreateCancelRequest;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.CreatePaymentRequest;
import com.iyzipay.request.RetrieveCheckoutFormRequest;
import com.ustamnerede.backend.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

/**
 * iyzico Java kütüphanesi (iyzipay-java) ile gerçek bağlantı.
 * Ders sunumundaki sınıflar: Options, Buyer, Address, BasketItem, CreateCheckoutFormInitializeRequest,
 * CheckoutFormInitialize, RetrieveCheckoutFormRequest, CheckoutForm.
 */
@Slf4j
@Component
public class IyzicoPaymentGateway implements PaymentGateway {

    /** iyzico Türkiye'deki kimlik numarasını zorunlu tutar; test ortamında bu örnek değer kabul edilir. */
    private static final String PLACEHOLDER_IDENTITY_NUMBER = "11111111111";

    private final AppProperties.Payment settings;

    public IyzicoPaymentGateway(AppProperties properties) {
        this.settings = properties.payment();
    }

    @Override
    public CheckoutSession startCheckout(PaymentOrder order, String callbackUrl) {
        CreateCheckoutFormInitializeRequest request = new CreateCheckoutFormInitializeRequest();
        request.setLocale(Locale.TR.getValue());
        request.setConversationId(order.conversationId());
        request.setPrice(money(order.amount()));
        request.setPaidPrice(money(order.amount()));
        request.setCurrency(Currency.TRY.name());
        request.setBasketId(order.basketId());
        request.setPaymentGroup(PaymentGroup.PRODUCT.name());
        request.setCallbackUrl(callbackUrl);
        request.setEnabledInstallments(List.of(1));
        request.setBuyer(buyer(order));
        request.setBillingAddress(address(order.buyer()));
        request.setBasketItems(List.of(basketItem(order)));
        if (order.cardUserKey() != null) {
            // Müşterinin daha önce sakladığı kartlar formda listelenir.
            request.setCardUserKey(order.cardUserKey());
        }

        CheckoutFormInitialize response = CheckoutFormInitialize.create(request, options());
        if (!isSuccess(response.getStatus())) {
            log.warn("iyzico ödeme formu başlatılamadı: {} {}", response.getErrorCode(), response.getErrorMessage());
            return new CheckoutSession(false, null, null, null, response.getErrorMessage());
        }
        return new CheckoutSession(true, response.getToken(), response.getCheckoutFormContent(),
                response.getPaymentPageUrl(), null);
    }

    @Override
    public CheckoutResult retrieveCheckout(String token, String conversationId) {
        // Not: iyzico yanıttaki conversationId'yi bu istekten yansıtır; ödemenin kendisi basketId ile eşleştirilir.
        RetrieveCheckoutFormRequest request = new RetrieveCheckoutFormRequest();
        request.setLocale(Locale.TR.getValue());
        request.setConversationId(conversationId);
        request.setToken(token);

        CheckoutForm form = CheckoutForm.retrieve(request, options());
        boolean paid = isSuccess(form.getStatus()) && "SUCCESS".equalsIgnoreCase(form.getPaymentStatus());
        if (!paid) {
            log.info("iyzico ödeme başarısız: {} {}", form.getErrorCode(), form.getErrorMessage());
        }
        return new CheckoutResult(paid, form.getConversationId(), form.getBasketId(), form.getPaidPrice(),
                form.getPaymentId(), form.getCardUserKey(), form.getCardToken(),
                paid ? null : nonBlank(form.getErrorMessage(), "Ödeme tamamlanmadı."));
    }

    @Override
    public ChargeResult chargeSavedCard(PaymentOrder order, String cardUserKey, String cardToken) {
        PaymentCard card = new PaymentCard();
        card.setCardUserKey(cardUserKey);
        card.setCardToken(cardToken);

        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setLocale(Locale.TR.getValue());
        request.setConversationId(order.conversationId());
        request.setPrice(money(order.amount()));
        request.setPaidPrice(money(order.amount()));
        request.setCurrency(Currency.TRY.name());
        request.setInstallment(1);
        request.setBasketId(order.basketId());
        request.setPaymentChannel(PaymentChannel.WEB.name());
        request.setPaymentGroup(PaymentGroup.PRODUCT.name());
        request.setPaymentCard(card);
        request.setBuyer(buyer(order));
        request.setBillingAddress(address(order.buyer()));
        request.setBasketItems(List.of(basketItem(order)));

        Payment payment = Payment.create(request, options());
        if (!isSuccess(payment.getStatus())) {
            log.info("iyzico kayıtlı kart çekimi başarısız: {} {}", payment.getErrorCode(), payment.getErrorMessage());
            return new ChargeResult(false, null, nonBlank(payment.getErrorMessage(), "Karttan çekim yapılamadı."));
        }
        return new ChargeResult(true, payment.getPaymentId(), null);
    }

    @Override
    public ChargeResult refund(String iyzicoPaymentId, String clientIp) {
        CreateCancelRequest request = new CreateCancelRequest();
        request.setLocale(Locale.TR.getValue());
        request.setConversationId(UUID.randomUUID().toString());
        request.setPaymentId(iyzicoPaymentId);
        request.setIp(nonBlank(clientIp, "127.0.0.1"));

        Cancel cancel = Cancel.create(request, options());
        if (!isSuccess(cancel.getStatus())) {
            log.warn("iyzico iade başarısız: {} {}", cancel.getErrorCode(), cancel.getErrorMessage());
            return new ChargeResult(false, null, nonBlank(cancel.getErrorMessage(), "İade yapılamadı."));
        }
        return new ChargeResult(true, cancel.getPaymentId(), null);
    }

    private Options options() {
        Options options = new Options();
        options.setApiKey(settings.apiKey());
        options.setSecretKey(settings.secretKey());
        options.setBaseUrl(settings.baseUrl());
        return options;
    }

    private static com.iyzipay.model.Buyer buyer(PaymentOrder order) {
        Buyer source = order.buyer();
        com.iyzipay.model.Buyer buyer = new com.iyzipay.model.Buyer();
        buyer.setId(String.valueOf(source.id()));
        buyer.setName(source.firstName());
        buyer.setSurname(source.lastName());
        buyer.setEmail(source.email());
        buyer.setGsmNumber(gsm(source.phone()));
        buyer.setIdentityNumber(PLACEHOLDER_IDENTITY_NUMBER);
        buyer.setRegistrationAddress(fullAddress(source));
        buyer.setCity(source.city());
        buyer.setCountry("Turkey");
        buyer.setIp(nonBlank(order.clientIp(), "127.0.0.1"));
        return buyer;
    }

    private static Address address(Buyer source) {
        Address address = new Address();
        address.setContactName(source.firstName() + " " + source.lastName());
        address.setCity(source.city());
        address.setCountry("Turkey");
        address.setAddress(fullAddress(source));
        return address;
    }

    /** Hizmet bedeli fiziksel ürün değildir: VIRTUAL kalem kargo adresi gerektirmez. */
    private static BasketItem basketItem(PaymentOrder order) {
        BasketItem item = new BasketItem();
        item.setId(order.basketId());
        item.setName(order.itemName());
        item.setCategory1("Hizmet");
        item.setItemType(BasketItemType.VIRTUAL.name());
        item.setPrice(money(order.amount()));
        return item;
    }

    /** "0532..." -> "+90532..."; telefonu olmayan müşteride iyzico'nun istediği alan örnek değerle doldurulur. */
    private static String gsm(String phone) {
        if (phone == null || phone.isBlank()) {
            return "+905000000000";
        }
        String digits = phone.replaceAll("\\D", "");
        if (digits.startsWith("90")) {
            return "+" + digits;
        }
        return "+90" + (digits.startsWith("0") ? digits.substring(1) : digits);
    }

    private static String fullAddress(Buyer source) {
        return source.addressLine() + ", " + source.district() + " / " + source.city();
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static boolean isSuccess(String status) {
        return Status.SUCCESS.getValue().equalsIgnoreCase(status);
    }

    private static String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
