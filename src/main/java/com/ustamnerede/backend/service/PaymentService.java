package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.PriceItemRequest;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.CheckoutStartResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.PaymentConfigResponse;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.BookingPriceItem;
import com.ustamnerede.backend.entity.Payment;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.PaymentMethod;
import com.ustamnerede.backend.entity.enums.PaymentRecordStatus;
import com.ustamnerede.backend.entity.enums.PaymentStatus;
import com.ustamnerede.backend.entity.enums.PaymentType;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.mapper.DtoMapper.Viewer;
import com.ustamnerede.backend.payment.PaymentGateway;
import com.ustamnerede.backend.payment.PaymentGateway.CheckoutResult;
import com.ustamnerede.backend.payment.PaymentGateway.ChargeResult;
import com.ustamnerede.backend.payment.PaymentGateway.CheckoutSession;
import com.ustamnerede.backend.payment.PaymentGateway.PaymentOrder;
import com.ustamnerede.backend.repository.BookingRepository;
import com.ustamnerede.backend.repository.PaymentRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * iyzico ödeme akışı:
 * <ol>
 *   <li>Randevu oluşturulurken müşteri kaporayı iyzico ödeme formuyla öder; kart iyzico'da saklanır.</li>
 *   <li>Usta işi bitirince ücreti kalem kalem girer ({@link #submitPrice}).</li>
 *   <li>Müşteri onaylar ({@link #approve}) ya da itiraz eder ({@link #dispute}).
 *       Süre içinde yanıt vermezse kalan tutar kayıtlı karttan otomatik çekilir ({@link #autoChargeIfDue}).</li>
 *   <li>Çekim başarısız olursa müşteri kalan tutarı yine ödeme formuyla öder.</li>
 * </ol>
 * Kart numarası bu uygulamaya hiç gelmez; yalnızca iyzico'nun verdiği kart anahtarları saklanır.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("priceSubmittedAt"), Sort.Order.desc("id"));

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final CurrentUserService currentUserService;
    private final PaymentGateway gateway;
    private final AppProperties properties;
    private final Clock clock;

    /** İstek bilgisi: iyzico istemci IP'sini ister; ödeme sonrası dönüş adresi sitenin dış adresine göre kurulur. */
    public record ClientContext(String ip, String baseUrl) {
    }

    public PaymentConfigResponse config() {
        AppProperties.Payment settings = properties.payment();
        return new PaymentConfigResponse(settings.enabled(), settings.depositAmount(), settings.approvalHours());
    }

    public boolean enabled() {
        return properties.payment().enabled();
    }

    // ------------------------------------------------------------------ BookingService'ten çağrılanlar

    /** Yeni randevu: kapora beklenir. Ödenmemiş borcu olan müşteri yeni randevu alamaz. */
    public void prepareNewBooking(Booking booking, User customer, Boolean termsAccepted) {
        if (!enabled()) {
            return;
        }
        if (!Boolean.TRUE.equals(termsAccepted)) {
            throw ApiException.badRequest("paymentTermsAccepted",
                    "Devam etmek için kapora ve ödeme koşullarını kabul etmelisiniz.");
        }
        if (bookingRepository.existsByCustomerIdAndPaymentStatus(customer.getId(), PaymentStatus.CHARGE_FAILED)) {
            throw ApiException.conflict("Ödenmemiş bir hizmet bedeliniz var. Yeni randevu almadan önce lütfen onu ödeyin.");
        }
        booking.setPaymentStatus(PaymentStatus.DEPOSIT_PENDING);
        booking.setDepositAmount(money(properties.payment().depositAmount()));
    }

    /** Usta randevuyu onaylamadan önce kapora ödenmiş olmalı. */
    public void ensureDepositPaid(Booking booking) {
        if (booking.getPaymentStatus() == PaymentStatus.DEPOSIT_PENDING) {
            throw ApiException.conflict("Müşterinin kaporayı ödemesi bekleniyor. Kapora ödenince randevuyu onaylayabilirsiniz.");
        }
    }

    /** Randevu reddedilir veya iptal edilirse ödenmiş kapora iade edilir. İade başarısızsa durum değişmez. */
    public void refundDepositIfPaid(Booking booking) {
        if (booking.getPaymentStatus() != PaymentStatus.DEPOSIT_PAID) {
            return;
        }
        Payment deposit = paymentRepository.findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(
                        booking.getId(), PaymentType.DEPOSIT, PaymentRecordStatus.SUCCESS)
                .orElseThrow(() -> new IllegalStateException("Kapora ödemesi bulunamadı: randevu " + booking.getId()));
        ChargeResult result = gateway.refund(deposit.getIyzicoPaymentId(), deposit.getClientIp());
        if (!result.success()) {
            throw ApiException.conflict("Kapora iadesi yapılamadı: " + result.errorMessage() + " Lütfen biraz sonra tekrar deneyin.");
        }
        deposit.setStatus(PaymentRecordStatus.REFUNDED);
        booking.setPaymentStatus(PaymentStatus.REFUNDED);
        booking.setPaymentNote("Kapora iade edildi.");
    }

    /**
     * Usta işi tamamlarken ücreti girer. Toplam kaporadan az olamaz.
     * Kalan tutar yoksa ödeme tamamlanır; varsa müşterinin onayı beklenir.
     */
    public void submitPrice(Booking booking, List<PriceItemRequest> items) {
        if (booking.getPaymentStatus() == PaymentStatus.NOT_REQUIRED) {
            return;
        }
        if (booking.getPaymentStatus() != PaymentStatus.DEPOSIT_PAID) {
            throw ApiException.conflict("Bu randevu için ücret girilemez (ödeme durumu: %s)."
                    .formatted(label(booking.getPaymentStatus())));
        }
        replaceItems(booking, items);
        LocalDateTime now = LocalDateTime.now(clock);
        booking.setPriceSubmittedAt(now);
        if (booking.remainingAmount().signum() == 0) {
            markPaid(booking, now);
            return;
        }
        booking.setPaymentStatus(PaymentStatus.AWAITING_APPROVAL);
        // İş erken bitirildiyse süre randevu saatinden başlar: usta gelmeden ücret girse bile
        // müşterinin kartından randevu saatinden önce otomatik çekim yapılamaz.
        LocalDateTime approvalStart = booking.getScheduledAt().isAfter(now) ? booking.getScheduledAt() : now;
        booking.setChargeDueAt(approvalStart.plusHours(properties.payment().approvalHours()));
        booking.setPaymentNote(null);
    }

    // ------------------------------------------------------------------ Müşteri

    /** Kapora için iyzico ödeme formunu başlatır. */
    @Transactional
    public CheckoutStartResponse startDeposit(Long bookingId, ClientContext client) {
        Booking booking = lockOwnBooking(bookingId);
        if (booking.getPaymentStatus() != PaymentStatus.DEPOSIT_PENDING) {
            throw ApiException.conflict("Bu randevunun kaporası ödenmiş ya da ödeme gerekmiyor.");
        }
        if (!BookingStatus.ACTIVE.contains(booking.getStatus())) {
            throw ApiException.conflict("İptal edilmiş veya reddedilmiş bir randevu için ödeme yapılamaz.");
        }
        return startCheckout(booking, PaymentType.DEPOSIT, booking.getDepositAmount(), client);
    }

    /** Kalan tutarı (kayıtlı kart yerine) ödeme formuyla öder: çekim başarısız olduysa ya da müşteri başka kart isterse. */
    @Transactional
    public CheckoutStartResponse startRemaining(Long bookingId, ClientContext client) {
        Booking booking = lockOwnBooking(bookingId);
        if (!EnumSet.of(PaymentStatus.AWAITING_APPROVAL, PaymentStatus.CHARGE_FAILED).contains(booking.getPaymentStatus())) {
            throw ApiException.conflict("Bu randevu için ödenecek bir tutar yok.");
        }
        return startCheckout(booking, PaymentType.REMAINING, booking.remainingAmount(), client);
    }

    /** Müşteri ücreti onaylar: kalan tutar kayıtlı karttan hemen çekilir. */
    @Transactional
    public BookingResponse approve(Long bookingId) {
        Booking booking = lockOwnBooking(bookingId);
        if (booking.getPaymentStatus() != PaymentStatus.AWAITING_APPROVAL) {
            throw ApiException.conflict("Onay bekleyen bir ücret yok.");
        }
        chargeRemaining(booking);
        return DtoMapper.toBooking(booking, Viewer.CUSTOMER, false);
    }

    /** Müşteri ücrete itiraz eder: otomatik çekim durur, karar yöneticiye kalır. */
    @Transactional
    public BookingResponse dispute(Long bookingId, String reason) {
        Booking booking = lockOwnBooking(bookingId);
        if (booking.getPaymentStatus() != PaymentStatus.AWAITING_APPROVAL) {
            throw ApiException.conflict("Yalnızca onay bekleyen bir ücrete itiraz edilebilir.");
        }
        booking.setPaymentStatus(PaymentStatus.DISPUTED);
        booking.setChargeDueAt(null);
        booking.setPaymentNote(InputNormalizer.text(reason));
        bookingRepository.flush();
        return DtoMapper.toBooking(booking, Viewer.CUSTOMER, false);
    }

    // ------------------------------------------------------------------ iyzico dönüşü

    /**
     * iyzico ödeme formu tamamlanınca tarayıcı buraya POST eder (callbackUrl).
     * Sonuç token ile iyzico'dan sorgulanır; istemcinin gönderdiği hiçbir bilgiye güvenilmez.
     *
     * @return tarayıcının yönlendirileceği site içi adres
     */
    @Transactional
    public String handleCallback(String conversationId, String token) {
        Payment payment = paymentRepository.findByConversationId(conversationId)
                .orElseThrow(() -> ApiException.notFound("Ödeme kaydı bulunamadı."));
        Booking booking = bookingRepository.findDetailedByIdForUpdate(payment.getBooking().getId()).orElseThrow();

        if (payment.getStatus() != PaymentRecordStatus.INITIATED) {
            return resultPath(booking, payment); // Aynı dönüş ikinci kez geldi: sonuç zaten işlendi.
        }
        if (token == null || !token.equals(payment.getCheckoutToken())) {
            throw ApiException.badRequest("Geçersiz ödeme dönüşü.");
        }

        CheckoutResult result = gateway.retrieveCheckout(token, conversationId);
        LocalDateTime now = LocalDateTime.now(clock);
        String expectedBasket = basketId(booking, payment);
        boolean valid = result.success()
                && expectedBasket.equals(result.basketId())
                && result.paidPrice() != null && result.paidPrice().compareTo(payment.getAmount()) == 0;
        if (result.success() && !valid) {
            log.error("iyzico ödemesi kayıtla eşleşmedi: ödeme {}, sepet {} / {}, tutar {} / {}", payment.getId(),
                    result.basketId(), expectedBasket, result.paidPrice(), payment.getAmount());
        }
        if (!valid) {
            payment.setStatus(PaymentRecordStatus.FAILED);
            payment.setErrorMessage(truncate(result.success() ? "Ödeme bilgileri eşleşmedi." : result.errorMessage()));
            payment.setCompletedAt(now);
            return resultPath(booking, payment);
        }

        payment.setStatus(PaymentRecordStatus.SUCCESS);
        payment.setIyzicoPaymentId(result.paymentId());
        payment.setCompletedAt(now);

        if (payment.getType() == PaymentType.DEPOSIT) {
            applyDeposit(booking, result);
        } else {
            markPaid(booking, now);
        }
        return resultPath(booking, payment);
    }

    // ------------------------------------------------------------------ Otomatik tahsilat ve yönetici

    /** Zamanlayıcı her randevu için ayrı işlemde çağırır; satır kilidi altında durum yeniden kontrol edilir. */
    @Transactional
    public void autoChargeIfDue(Long bookingId) {
        Booking booking = bookingRepository.findDetailedByIdForUpdate(bookingId).orElse(null);
        LocalDateTime now = LocalDateTime.now(clock);
        if (booking == null || booking.getPaymentStatus() != PaymentStatus.AWAITING_APPROVAL
                || booking.getChargeDueAt() == null || booking.getChargeDueAt().isAfter(now)) {
            return;
        }
        log.info("Onay süresi doldu, kalan tutar kayıtlı karttan çekiliyor: randevu {}", bookingId);
        chargeRemaining(booking);
    }

    @Transactional(readOnly = true)
    public List<Long> dueBookingIds() {
        return bookingRepository.findIdsDueForCharge(PaymentStatus.AWAITING_APPROVAL, LocalDateTime.now(clock));
    }

    /** Yönetici: itiraz edilen ve tahsil edilemeyen ödemeler. */
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> listIssues(int page, int size) {
        var bookings = bookingRepository.findAllByPaymentStatusIn(
                EnumSet.of(PaymentStatus.DISPUTED, PaymentStatus.CHARGE_FAILED), Paging.of(page, size, NEWEST_FIRST));
        return PageResponse.of(bookings, booking -> DtoMapper.toBooking(booking, Viewer.ADMIN, false));
    }

    /** Yönetici itirazı karara bağlar: gerekirse ücreti düzeltir, kalan tutar kayıtlı karttan çekilir. */
    @Transactional
    public BookingResponse resolveDispute(Long bookingId, List<PriceItemRequest> items) {
        Booking booking = bookingRepository.findDetailedByIdForUpdate(bookingId)
                .orElseThrow(() -> ApiException.notFound("Randevu bulunamadı."));
        if (booking.getPaymentStatus() != PaymentStatus.DISPUTED) {
            throw ApiException.conflict("Bu randevuda itiraz edilmiş bir ücret yok.");
        }
        if (items != null && !items.isEmpty()) {
            replaceItems(booking, items);
        }
        chargeRemaining(booking);
        return DtoMapper.toBooking(booking, Viewer.ADMIN, false);
    }

    // ------------------------------------------------------------------ Yardımcılar

    private CheckoutStartResponse startCheckout(Booking booking, PaymentType type, BigDecimal amount, ClientContext client) {
        User customer = booking.getCustomer();
        Payment payment = newPayment(booking, type, PaymentMethod.CHECKOUT_FORM, amount, client.ip());
        String callbackUrl = trimSlash(client.baseUrl()) + "/api/payments/callback/" + payment.getConversationId();

        CheckoutSession session = gateway.startCheckout(order(booking, payment), callbackUrl);
        if (!session.success()) {
            throw new ApiException(org.springframework.http.HttpStatus.BAD_GATEWAY,
                    "Ödeme sayfası açılamadı: " + session.errorMessage());
        }
        payment.setCheckoutToken(session.token());
        paymentRepository.save(payment);
        log.info("iyzico ödeme formu başlatıldı: randevu {}, {} {} TL, müşteri {}",
                booking.getId(), type, amount, customer.getId());
        return new CheckoutStartResponse(booking.getId(), type, amount, session.checkoutFormContent(), session.paymentPageUrl());
    }

    /** Kalan tutarı kayıtlı karttan çeker. Kart yoksa veya çekim reddedilirse müşteri formla ödemeye yönlendirilir. */
    private void chargeRemaining(Booking booking) {
        LocalDateTime now = LocalDateTime.now(clock);
        BigDecimal remaining = booking.remainingAmount();
        booking.setChargeDueAt(null);
        if (remaining.signum() == 0) {
            markPaid(booking, now);
            return;
        }
        String cardUserKey = booking.getCustomer().getIyzicoCardUserKey();
        if (cardUserKey == null || booking.getCardToken() == null) {
            booking.setPaymentStatus(PaymentStatus.CHARGE_FAILED);
            booking.setPaymentNote("Kayıtlı kart bulunamadı. Kalan tutarı ödeme formuyla ödeyebilirsiniz.");
            return;
        }

        String ip = paymentRepository.findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(
                        booking.getId(), PaymentType.DEPOSIT, PaymentRecordStatus.SUCCESS)
                .map(Payment::getClientIp).orElse(null);
        Payment payment = newPayment(booking, PaymentType.REMAINING, PaymentMethod.SAVED_CARD, remaining, ip);
        ChargeResult result = gateway.chargeSavedCard(order(booking, payment), cardUserKey, booking.getCardToken());
        payment.setCompletedAt(now);
        if (result.success()) {
            payment.setStatus(PaymentRecordStatus.SUCCESS);
            payment.setIyzicoPaymentId(result.paymentId());
            markPaid(booking, now);
        } else {
            payment.setStatus(PaymentRecordStatus.FAILED);
            payment.setErrorMessage(truncate(result.errorMessage()));
            booking.setPaymentStatus(PaymentStatus.CHARGE_FAILED);
            booking.setPaymentNote(truncate("Kayıtlı karttan çekilemedi: " + result.errorMessage()
                    + " Kalan tutarı ödeme formuyla ödeyebilirsiniz."));
        }
        paymentRepository.save(payment);
    }

    private void applyDeposit(Booking booking, CheckoutResult result) {
        if (result.cardUserKey() != null && result.cardToken() != null) {
            booking.getCustomer().setIyzicoCardUserKey(result.cardUserKey());
            booking.setCardToken(result.cardToken());
        }
        if (!BookingStatus.ACTIVE.contains(booking.getStatus())) {
            // Müşteri ödeme formundayken randevu iptal edildi / reddedildi: kapora hemen iade edilir.
            booking.setPaymentStatus(PaymentStatus.DEPOSIT_PAID);
            paymentRepository.flush();
            try {
                refundDepositIfPaid(booking);
            } catch (ApiException e) {
                booking.setPaymentNote("Randevu iptal edildiği için kapora iade edilecek; otomatik iade başarısız oldu.");
                log.error("Kapora iadesi başarısız: randevu {}", booking.getId());
            }
            return;
        }
        booking.setPaymentStatus(PaymentStatus.DEPOSIT_PAID);
        booking.setPaymentNote(booking.getCardToken() == null
                ? "Kart kaydedilmedi: iş bitince kalan tutarı ödeme formuyla ödemeniz gerekecek." : null);
    }

    private void replaceItems(Booking booking, List<PriceItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw ApiException.badRequest("items", "En az bir ücret kalemi girin (ör. İşçilik).");
        }
        BigDecimal total = items.stream().map(i -> money(i.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deposit = booking.getDepositAmount() == null ? BigDecimal.ZERO : booking.getDepositAmount();
        if (total.compareTo(deposit) < 0) {
            throw ApiException.badRequest("items",
                    "Toplam ücret (%s TL) alınan kaporadan (%s TL) az olamaz.".formatted(total, deposit));
        }
        booking.getPriceItems().clear();
        bookingRepository.flush();
        int position = 0;
        for (PriceItemRequest request : items) {
            BookingPriceItem item = new BookingPriceItem();
            item.setBooking(booking);
            item.setPosition(position++);
            item.setDescription(request.description().trim());
            item.setAmount(money(request.amount()));
            booking.getPriceItems().add(item);
        }
        booking.setTotalAmount(total);
    }

    private Payment newPayment(Booking booking, PaymentType type, PaymentMethod method, BigDecimal amount, String ip) {
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setType(type);
        payment.setMethod(method);
        payment.setAmount(money(amount));
        payment.setConversationId(UUID.randomUUID().toString());
        payment.setClientIp(ip);
        return paymentRepository.save(payment);
    }

    private static PaymentOrder order(Booking booking, Payment payment) {
        User customer = booking.getCustomer();
        String item = (payment.getType() == PaymentType.DEPOSIT ? "Kapora" : "Hizmet bedeli")
                + " - " + booking.getCategory().getName() + " (Randevu #" + booking.getId() + ")";
        var buyer = new PaymentGateway.Buyer(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getEmail(), customer.getPhone(), booking.getAddressCity(), booking.getAddressDistrict(),
                booking.getAddressLine());
        return new PaymentOrder(payment.getConversationId(), basketId(booking, payment),
                payment.getAmount(), item, buyer, payment.getClientIp(), customer.getIyzicoCardUserKey());
    }

    private static String basketId(Booking booking, Payment payment) {
        return "RANDEVU-" + booking.getId() + "-" + payment.getId();
    }

    private void markPaid(Booking booking, LocalDateTime now) {
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setPaidAt(now);
        booking.setChargeDueAt(null);
        booking.setPaymentNote(null);
    }

    private Booking lockOwnBooking(Long bookingId) {
        if (!enabled()) {
            throw ApiException.conflict("Ödeme altyapısı şu anda kapalı.");
        }
        User customer = currentUserService.requireUser();
        Booking booking = bookingRepository.findDetailedByIdForUpdate(bookingId)
                .orElseThrow(() -> ApiException.notFound("Randevu bulunamadı."));
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("Bu randevu size ait değil.");
        }
        return booking;
    }

    private static String resultPath(Booking booking, Payment payment) {
        boolean ok = payment.getStatus() == PaymentRecordStatus.SUCCESS;
        String path = "/odeme-sonuc?durum=" + (ok ? "basarili" : "basarisiz")
                + "&randevu=" + booking.getId()
                + "&tur=" + (payment.getType() == PaymentType.DEPOSIT ? "kapora" : "kalan");
        if (!ok && payment.getErrorMessage() != null) {
            path += "&mesaj=" + URLEncoder.encode(payment.getErrorMessage(), StandardCharsets.UTF_8);
        }
        return path;
    }

    static String label(PaymentStatus status) {
        return switch (status) {
            case NOT_REQUIRED -> "Ödeme yok";
            case DEPOSIT_PENDING -> "Kapora bekleniyor";
            case DEPOSIT_PAID -> "Kapora ödendi";
            case AWAITING_APPROVAL -> "Onay bekliyor";
            case DISPUTED -> "İtiraz edildi";
            case PAID -> "Ödendi";
            case CHARGE_FAILED -> "Tahsil edilemedi";
            case REFUNDED -> "İade edildi";
        };
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static String trimSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() <= 500 ? text : text.substring(0, 500);
    }
}
