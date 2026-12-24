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

@Slf4j
@Component
public class IyzicoOdemeSaglayici implements OdemeSaglayici {

    private static final String PLACEHOLDER_IDENTITY_NUMBER = "11111111111";

    private final AppProperties.Payment settings;

    public IyzicoOdemeSaglayici(AppProperties ayarlar) {
        this.settings = ayarlar.payment();
    }

    @Override
    public CheckoutSession odemeFormuBaslat(PaymentOrder siparis, String callbackUrl) {
        CreateCheckoutFormInitializeRequest istek = new CreateCheckoutFormInitializeRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(siparis.conversationId());
        istek.setPrice(paraYaz(siparis.amount()));
        istek.setPaidPrice(paraYaz(siparis.amount()));
        istek.setCurrency(Currency.TRY.name());
        istek.setBasketId(siparis.basketId());
        istek.setPaymentGroup(PaymentGroup.PRODUCT.name());
        istek.setCallbackUrl(callbackUrl);
        istek.setEnabledInstallments(List.of(1));
        istek.setBuyer(aliciHazirla(siparis));
        istek.setBillingAddress(adresHazirla(siparis.buyer()));
        istek.setBasketItems(List.of(sepetKalemi(siparis)));
        if (siparis.cardUserKey() != null) {
            istek.setCardUserKey(siparis.cardUserKey());
        }

        CheckoutFormInitialize response = CheckoutFormInitialize.create(istek, baglantiAyarlari());
        if (!basariliMi(response.getStatus())) {
            log.warn("iyzico ödeme formu başlatılamadı: {} {}", response.getErrorCode(), response.getErrorMessage());
            return new CheckoutSession(false, null, null, null, response.getErrorMessage());
        }
        return new CheckoutSession(true, response.getToken(), response.getCheckoutFormContent(),
                response.getPaymentPageUrl(), null);
    }

    @Override
    public CheckoutResult odemeSonucuSor(String token, String conversationId) {
        RetrieveCheckoutFormRequest istek = new RetrieveCheckoutFormRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(conversationId);
        istek.setToken(token);

        CheckoutForm form = CheckoutForm.retrieve(istek, baglantiAyarlari());
        boolean paid = basariliMi(form.getStatus()) && "SUCCESS".equalsIgnoreCase(form.getPaymentStatus());
        if (!paid) {
            log.info("iyzico ödeme başarısız: {} {}", form.getErrorCode(), form.getErrorMessage());
        }
        return new CheckoutResult(paid, form.getConversationId(), form.getBasketId(), form.getPaidPrice(),
                form.getPaymentId(), form.getCardUserKey(), form.getCardToken(),
                paid ? null : bosDegilse(form.getErrorMessage(), "Ödeme tamamlanmadı."));
    }

    @Override
    public ChargeResult kayitliKarttanCek(PaymentOrder siparis, String cardUserKey, String cardToken) {
        PaymentCard card = new PaymentCard();
        card.setCardUserKey(cardUserKey);
        card.setCardToken(cardToken);

        CreatePaymentRequest istek = new CreatePaymentRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(siparis.conversationId());
        istek.setPrice(paraYaz(siparis.amount()));
        istek.setPaidPrice(paraYaz(siparis.amount()));
        istek.setCurrency(Currency.TRY.name());
        istek.setInstallment(1);
        istek.setBasketId(siparis.basketId());
        istek.setPaymentChannel(PaymentChannel.WEB.name());
        istek.setPaymentGroup(PaymentGroup.PRODUCT.name());
        istek.setPaymentCard(card);
        istek.setBuyer(aliciHazirla(siparis));
        istek.setBillingAddress(adresHazirla(siparis.buyer()));
        istek.setBasketItems(List.of(sepetKalemi(siparis)));

        Payment odeme = Payment.create(istek, baglantiAyarlari());
        if (!basariliMi(odeme.getStatus())) {
            log.info("iyzico kayıtlı kart çekimi başarısız: {} {}", odeme.getErrorCode(), odeme.getErrorMessage());
            return new ChargeResult(false, null, bosDegilse(odeme.getErrorMessage(), "Karttan çekim yapılamadı."));
        }
        return new ChargeResult(true, odeme.getPaymentId(), null);
    }

    @Override
    public ChargeResult iadeEt(String iyzicoPaymentId, String clientIp) {
        CreateCancelRequest istek = new CreateCancelRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(UUID.randomUUID().toString());
        istek.setPaymentId(iyzicoPaymentId);
        istek.setIp(bosDegilse(clientIp, "127.0.0.1"));

        Cancel cancel = Cancel.create(istek, baglantiAyarlari());
        if (!basariliMi(cancel.getStatus())) {
            log.warn("iyzico iade başarısız: {} {}", cancel.getErrorCode(), cancel.getErrorMessage());
            return new ChargeResult(false, null, bosDegilse(cancel.getErrorMessage(), "İade yapılamadı."));
        }
        return new ChargeResult(true, cancel.getPaymentId(), null);
    }

    private Options baglantiAyarlari() {
        Options options = new Options();
        options.setApiKey(settings.apiKey());
        options.setSecretKey(settings.secretKey());
        options.setBaseUrl(settings.baseUrl());
        return options;
    }

    private static com.iyzipay.model.Buyer aliciHazirla(PaymentOrder siparis) {
        Buyer source = siparis.buyer();
        com.iyzipay.model.Buyer buyer = new com.iyzipay.model.Buyer();
        buyer.setId(String.valueOf(source.id()));
        buyer.setName(source.firstName());
        buyer.setSurname(source.lastName());
        buyer.setEmail(source.email());
        buyer.setGsmNumber(telefonBicimi(source.phone()));
        buyer.setIdentityNumber(PLACEHOLDER_IDENTITY_NUMBER);
        buyer.setRegistrationAddress(acikAdres(source));
        buyer.setCity(source.city());
        buyer.setCountry("Turkey");
        buyer.setIp(bosDegilse(siparis.clientIp(), "127.0.0.1"));
        return buyer;
    }

    private static Address adresHazirla(Buyer source) {
        Address adres = new Address();
        adres.setContactName(source.firstName() + " " + source.lastName());
        adres.setCity(source.city());
        adres.setCountry("Turkey");
        adres.setAddress(acikAdres(source));
        return adres;
    }

    private static BasketItem sepetKalemi(PaymentOrder siparis) {
        BasketItem kalem = new BasketItem();
        kalem.setId(siparis.basketId());
        kalem.setName(siparis.itemName());
        kalem.setCategory1("Hizmet");
        kalem.setItemType(BasketItemType.VIRTUAL.name());
        kalem.setPrice(paraYaz(siparis.amount()));
        return kalem;
    }

    private static String telefonBicimi(String telefon) {
        if (telefon == null || telefon.isBlank()) {
            return "+905000000000";
        }
        String digits = telefon.replaceAll("\\D", "");
        if (digits.startsWith("90")) {
            return "+" + digits;
        }
        return "+90" + (digits.startsWith("0") ? digits.substring(1) : digits);
    }

    private static String acikAdres(Buyer source) {
        return source.addressLine() + ", " + source.district() + " / " + source.city();
    }

    private static BigDecimal paraYaz(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static boolean basariliMi(String durum) {
        return Status.SUCCESS.getValue().equalsIgnoreCase(durum);
    }

    private static String bosDegilse(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
