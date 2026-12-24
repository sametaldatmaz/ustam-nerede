package com.ustamnerede.backend.api;

import com.jayway.jsonpath.JsonPath;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.payment.OdemeSaglayici;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.KullaniciRepository;
import com.ustamnerede.backend.service.OdemeService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.payment.api-key=test-key", "app.payment.secret-key=test-secret",
        "app.payment.deposit-amount=100.00", "app.payment.approval-hours=24",
        "app.payment.public-url=https://site.test"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PaymentFlowTest {

    private static final String PASSWORD = "Gizli1234";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private KullaniciRepository kullaniciRepository;
    @Autowired
    private UstaRepository ustaRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private OdemeService odemeService;
    @Autowired
    private FakeGateway odemeSaglayici;

    private String adminToken;
    private long electricId;
    private Provider usta;
    private String musteri;

    @TestConfiguration
    static class FakeGatewayConfig {
        @Bean
        @Primary
        FakeGateway fakeGateway() {
            return new FakeGateway();
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        odemeSaglayici.reset();
        Kullanici admin = new Kullanici();
        admin.setFirstName("Test");
        admin.setLastName("Yönetici");
        admin.setEmail(uniqueEmail("admin"));
        admin.setPasswordHash(passwordEncoder.encode(PASSWORD));
        admin.setRole(Rol.ADMIN);
        kullaniciRepository.saveAndFlush(admin);
        adminToken = login(admin.getEmail());
        electricId = categoryIdByName("Elektrikçi");
        usta = createApprovedProvider();
        musteri = register(uniqueEmail("musteri"), "CUSTOMER", null);
    }

    @Test
    void configIsPublic() throws Exception {
        mvc.perform(get("/api/payments/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.depositAmount").value(100.0))
                .andExpect(jsonPath("$.approvalHours").value(24));
    }

    @Test
    void bookingRequiresTermsAndWaitsForDepositBeforeConfirmation() throws Exception {
        perform(post("/api/bookings"), musteri, bookingJson(futureSlot(3), false))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.paymentTermsAccepted").exists());

        long id = createBooking(futureSlot(3));
        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.payment.status").value("DEPOSIT_PENDING"))
                .andExpect(jsonPath("$.payment.depositAmount").value(100.0));

        perform(put("/api/bookings/" + id + "/status"), usta.token, "{\"status\":\"CONFIRMED\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void depositViaCheckoutFormSavesCardAndRedirectsToResultPage() throws Exception {
        long id = createBooking(futureSlot(3));

        String body = perform(post("/api/payments/bookings/" + id + "/deposit"), musteri, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.checkoutFormContent").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        assertThat(odemeSaglayici.lastCallbackUrl).startsWith("https://site.test/api/payments/callback/");
        assertThat(JsonPath.<String>read(body, "$.paymentPageUrl")).isNotBlank();

        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", "sahte"))
                .andExpect(status().isBadRequest());

        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", odemeSaglayici.lastToken))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", "/odeme-sonuc?durum=basarili&randevu=" + id + "&tur=kapora"));

        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.payment.status").value("DEPOSIT_PAID"))
                .andExpect(jsonPath("$.payment.cardSaved").value(true));

        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", odemeSaglayici.lastToken))
                .andExpect(status().isSeeOther());
        assertThat(odemeSaglayici.retrieveCalls).isEqualTo(1);
    }

    @Test
    void failedCheckoutKeepsDepositPendingAndShowsReason() throws Exception {
        long id = createBooking(futureSlot(3));
        perform(post("/api/payments/bookings/" + id + "/deposit"), musteri, null).andExpect(status().isOk());
        odemeSaglayici.checkoutSucceeds = false;

        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", odemeSaglayici.lastToken))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", startsWith("/odeme-sonuc?durum=basarisiz&randevu=" + id)));
        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.payment.status").value("DEPOSIT_PENDING"));
    }

    @Test
    void providerPriceThenCustomerApprovalChargesSavedCard() throws Exception {
        long id = paidAndCompleted("""
                [{"description":"İşçilik","amount":600},{"description":"Priz","amount":250}]""");

        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.payment.status").value("AWAITING_APPROVAL"))
                .andExpect(jsonPath("$.payment.totalAmount").value(850.0))
                .andExpect(jsonPath("$.payment.remainingAmount").value(750.0))
                .andExpect(jsonPath("$.payment.items.length()").value(2))
                .andExpect(jsonPath("$.payment.chargeDueAt").isNotEmpty());

        perform(post("/api/payments/bookings/" + id + "/approve"), musteri, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payment.status").value("PAID"));
        assertThat(odemeSaglayici.charged).containsExactly(new BigDecimal("750.00"));
    }

    @Test
    void earlyCompletionIsAllowedButAutoChargeWaitsForAppointmentTime() throws Exception {
        long id = paidAndConfirmed();
        perform(put("/api/bookings/" + id + "/status"), usta.token,
                "{\"status\":\"COMPLETED\",\"items\":[{\"description\":\"İşçilik\",\"amount\":300}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.payment.status").value("AWAITING_APPROVAL"))
                .andExpect(jsonPath("$.payment.chargeDueAt").value(startsWith(
                        futureSlot(3).plusHours(24).truncatedTo(ChronoUnit.MINUTES).toString())));

        perform(post("/api/payments/bookings/" + id + "/approve"), musteri, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payment.status").value("PAID"));
        assertThat(odemeSaglayici.charged).containsExactly(new BigDecimal("200.00"));
    }

    @Test
    void completingWithoutPriceOrBelowDepositIsRejected() throws Exception {
        long id = paidAndConfirmed();
        moveBookingToPast(id);
        perform(put("/api/bookings/" + id + "/status"), usta.token, "{\"status\":\"COMPLETED\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.items").exists());
        perform(put("/api/bookings/" + id + "/status"), usta.token,
                "{\"status\":\"COMPLETED\",\"items\":[{\"description\":\"İşçilik\",\"amount\":50}]}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void disputeStopsAutoChargeAndAdminResolvesWithAdjustedPrice() throws Exception {
        long id = paidAndCompleted("[{\"description\":\"İşçilik\",\"amount\":1500}]");

        perform(post("/api/payments/bookings/" + id + "/dispute"), musteri, "{\"reason\":\"Fiyat konuşulandan yüksek\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payment.status").value("DISPUTED"))
                .andExpect(jsonPath("$.payment.chargeDueAt").doesNotExist());

        perform(get("/api/admin/payments/issues"), adminToken, null)
                .andExpect(jsonPath("$.content[?(@.id == " + id + ")]").exists());

        perform(post("/api/admin/payments/bookings/" + id + "/resolve"), adminToken,
                "{\"items\":[{\"description\":\"İşçilik (düzeltildi)\",\"amount\":900}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payment.status").value("PAID"))
                .andExpect(jsonPath("$.payment.totalAmount").value(900.0));
        assertThat(odemeSaglayici.charged).containsExactly(new BigDecimal("800.00"));
    }

    @Test
    void autoChargeAfterDeadlineAndFailedChargeBlocksNewBookingsUntilPaid() throws Exception {
        long id = paidAndCompleted("[{\"description\":\"İşçilik\",\"amount\":400}]");

        odemeService.suresiDolduysaTahsilEt(id);
        assertThat(odemeSaglayici.charged).isEmpty();

        odemeSaglayici.chargeSucceeds = false;
        entityManager.flush();
        entityManager.createQuery("update Randevu b set b.chargeDueAt = :at where b.id = :id")
                .setParameter("at", LocalDateTime.now().minusMinutes(1)).setParameter("id", id).executeUpdate();
        entityManager.clear();
        odemeService.suresiDolduysaTahsilEt(id);
        entityManager.flush();
        entityManager.clear();

        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.payment.status").value("CHARGE_FAILED"))
                .andExpect(jsonPath("$.payment.note").value(startsWith("Kayıtlı karttan çekilemedi")));

        perform(post("/api/bookings"), musteri, bookingJson(futureSlot(9), true))
                .andExpect(status().isConflict());

        perform(post("/api/payments/bookings/" + id + "/remaining"), musteri, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(300.0));
        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", odemeSaglayici.lastToken))
                .andExpect(header().string("Location", "/odeme-sonuc?durum=basarili&randevu=" + id + "&tur=kalan"));
        perform(get("/api/bookings/" + id), musteri, null)
                .andExpect(jsonPath("$.payment.status").value("PAID"));
        perform(post("/api/bookings"), musteri, bookingJson(futureSlot(9), true))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectingPaidBookingRefundsDeposit() throws Exception {
        long id = createBooking(futureSlot(3));
        payDeposit(id);
        perform(put("/api/bookings/" + id + "/status"), usta.token, "{\"status\":\"REJECTED\",\"reason\":\"Müsait değilim\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payment.status").value("REFUNDED"));
        assertThat(odemeSaglayici.refunded).hasSize(1);
    }

    @Test
    void otherCustomersCannotPayOrApprove() throws Exception {
        long id = createBooking(futureSlot(3));
        String other = register(uniqueEmail("baska"), "CUSTOMER", null);
        perform(post("/api/payments/bookings/" + id + "/deposit"), other, null).andExpect(status().isForbidden());
        perform(post("/api/payments/bookings/" + id + "/deposit"), usta.token, null).andExpect(status().isForbidden());
    }

    private long paidAndConfirmed() throws Exception {
        long id = createBooking(futureSlot(3));
        payDeposit(id);
        perform(put("/api/bookings/" + id + "/status"), usta.token, "{\"status\":\"CONFIRMED\"}")
                .andExpect(status().isOk());
        return id;
    }

    private long paidAndCompleted(String itemsJson) throws Exception {
        long id = paidAndConfirmed();
        moveBookingToPast(id);
        perform(put("/api/bookings/" + id + "/status"), usta.token,
                "{\"status\":\"COMPLETED\",\"items\":" + itemsJson + "}")
                .andExpect(status().isOk());
        return id;
    }

    private void payDeposit(long id) throws Exception {
        perform(post("/api/payments/bookings/" + id + "/deposit"), musteri, null).andExpect(status().isOk());
        mvc.perform(post(odemeSaglayici.lastCallbackPath()).param("token", odemeSaglayici.lastToken))
                .andExpect(header().string("Location", startsWith("/odeme-sonuc?durum=basarili")));
    }

    private long createBooking(LocalDateTime at) throws Exception {
        String body = perform(post("/api/bookings"), musteri, bookingJson(at, true))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private record Provider(long id, String token) {
    }

    private Provider createApprovedProvider() throws Exception {
        String eposta = uniqueEmail("usta");
        String token = register(eposta, "PROVIDER", "İstanbul");
        long id = ustaRepository.findByUserId(kullaniciRepository.findByEmail(eposta).orElseThrow().getId()).orElseThrow().getId();
        perform(put("/api/providers/me"), token, """
                {"headline":"Elektrik Ustası","photoUrl":"https://images.unsplash.com/photo-1","bio":"Test ustası",
                 "experienceYears":10,"city":"İstanbul","district":"Kadıköy","available":true,"categoryIds":[%d]}"""
                .formatted(electricId)).andExpect(status().isOk());
        perform(put("/api/admin/providers/" + id + "/approval"), adminToken, "{\"value\":true}").andExpect(status().isOk());
        return new Provider(id, token);
    }

    private void moveBookingToPast(long randevuId) {
        entityManager.flush();
        entityManager.createQuery("update Randevu b set b.scheduledAt = :at where b.id = :id")
                .setParameter("at", LocalDateTime.now().minusHours(3)).setParameter("id", randevuId).executeUpdate();
        entityManager.clear();
    }

    private String register(String eposta, String role, String il) throws Exception {
        String json = """
                {"firstName":"Test","lastName":"Kullanıcı","email":"%s","password":"%s","role":"%s"%s}"""
                .formatted(eposta, PASSWORD, role, il == null ? "" : ",\"city\":\"" + il + "\"");
        String body = perform(post("/api/auth/register"), null, json)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String login(String eposta) throws Exception {
        String body = perform(post("/api/auth/login"), null,
                "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(eposta, PASSWORD))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private long categoryIdByName(String name) throws Exception {
        String body = mvc.perform(get("/api/categories")).andReturn().getResponse().getContentAsString();
        Number id = JsonPath.<List<Number>>read(body, "$[?(@.name == '" + name + "')].id").getFirst();
        return id.longValue();
    }

    private ResultActions perform(MockHttpServletRequestBuilder istek, String token, String json) throws Exception {
        if (token != null) {
            istek.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            istek.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(istek);
    }

    private String bookingJson(LocalDateTime at, boolean termsAccepted) {
        return """
                {"providerId":%d,"categoryId":%d,"scheduledAt":"%s","city":"İstanbul","district":"Kadıköy",
                 "addressLine":"Test Sok. No:1","description":"Priz çalışmıyor","paymentTermsAccepted":%s}"""
                .formatted(usta.id, electricId, at.truncatedTo(ChronoUnit.MINUTES), termsAccepted);
    }

    private static LocalDateTime futureSlot(int daysAhead) {
        return LocalDateTime.now().plusDays(daysAhead).withHour(10).truncatedTo(ChronoUnit.HOURS);
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@test.local";
    }

    static class FakeGateway implements OdemeSaglayici {
        boolean checkoutSucceeds;
        boolean chargeSucceeds;
        String lastToken;
        String lastCallbackUrl;
        int retrieveCalls;
        final Map<String, PaymentOrder> orders = new HashMap<>();
        final List<BigDecimal> charged = new ArrayList<>();
        final List<String> refunded = new ArrayList<>();

        void reset() {
            checkoutSucceeds = true;
            chargeSucceeds = true;
            lastToken = null;
            lastCallbackUrl = null;
            retrieveCalls = 0;
            orders.clear();
            charged.clear();
            refunded.clear();
        }

        String lastCallbackPath() {
            return lastCallbackUrl.replace("https://site.test", "");
        }

        @Override
        public CheckoutSession odemeFormuBaslat(PaymentOrder siparis, String callbackUrl) {
            lastToken = "tok-" + UUID.randomUUID();
            lastCallbackUrl = callbackUrl;
            orders.put(lastToken, siparis);
            return new CheckoutSession(true, lastToken, "<script>iyzico</script>", "https://sandbox.test/pay/" + lastToken, null);
        }

        @Override
        public CheckoutResult odemeSonucuSor(String token, String conversationId) {
            retrieveCalls++;
            PaymentOrder siparis = orders.get(token);
            if (!checkoutSucceeds) {
                return new CheckoutResult(false, siparis.conversationId(), siparis.basketId(), null, null, null, null, "Kart reddedildi");
            }
            return new CheckoutResult(true, conversationId, siparis.basketId(), siparis.amount(), "pay-" + token,
                    "card-user-key", "card-token", null);
        }

        @Override
        public ChargeResult kayitliKarttanCek(PaymentOrder siparis, String cardUserKey, String cardToken) {
            if (!chargeSucceeds) {
                return new ChargeResult(false, null, "Yetersiz bakiye.");
            }
            charged.add(siparis.amount());
            return new ChargeResult(true, "charge-" + UUID.randomUUID(), null);
        }

        @Override
        public ChargeResult iadeEt(String iyzicoPaymentId, String clientIp) {
            refunded.add(iyzicoPaymentId);
            return new ChargeResult(true, iyzicoPaymentId, null);
        }
    }
}
