package com.ustamnerede.backend.api;

import com.jayway.jsonpath.JsonPath;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.KullaniciRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"app.payment.api-key=", "app.payment.secret-key="})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {

    private static final String PASSWORD = "Gizli1234";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private KullaniciRepository kullaniciRepository;
    @Autowired
    private UstaRepository ustaRepository;
    @Autowired
    private RandevuRepository randevuRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EntityManager entityManager;

    private String adminToken;
    private long electricId;

    @BeforeEach
    void setUp() throws Exception {
        Kullanici admin = new Kullanici();
        admin.setFirstName("Test");
        admin.setLastName("Yönetici");
        admin.setEmail(uniqueEmail("admin"));
        admin.setPasswordHash(passwordEncoder.encode(PASSWORD));
        admin.setRole(Rol.ADMIN);
        kullaniciRepository.saveAndFlush(admin);
        adminToken = login(admin.getEmail(), PASSWORD);
        electricId = categoryIdByName("Elektrikçi");
    }

    @Test
    void sitePagesAreServedWithoutLogin() throws Exception {
        for (String path : new String[]{"/index.html", "/stil.css", "/ortak.js", "/giris", "/odeme-sonuc"}) {
            perform(get(path), null, null).andExpect(status().isOk());
        }
        perform(get("/olmayan-sayfa"), null, null).andExpect(status().isNotFound());
    }

    @Test
    void registerCreatesUserWithHashedPasswordAndHidesHash() throws Exception {
        String eposta = uniqueEmail("musteri");
        perform(post("/api/auth/register"), null, registerJson(eposta, "CUSTOMER", null))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(eposta))
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());

        Kullanici saved = kullaniciRepository.findByEmail(eposta).orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$2").isNotEqualTo(PASSWORD);
    }

    @Test
    void duplicateEmailIsRejectedIgnoringCase() throws Exception {
        String eposta = uniqueEmail("tekrar");
        register(eposta, "CUSTOMER", null);
        perform(post("/api/auth/register"), null, registerJson(eposta.toUpperCase(), "CUSTOMER", null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fieldErrors.email").value("Bu e-posta adresiyle kayıtlı bir hesap zaten var."));
    }

    @Test
    void registrationValidatesInputAndBlocksAdminRole() throws Exception {
        perform(post("/api/auth/register"), null, """
                {"firstName":"A","lastName":"","email":"gecersiz","password":"kisa","role":"CUSTOMER"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists())
                .andExpect(jsonPath("$.fieldErrors.lastName").exists());

        perform(post("/api/auth/register"), null, registerJson(uniqueEmail("hacker"), "ADMIN", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Yönetici hesabı kayıt yoluyla oluşturulamaz."));
    }

    @Test
    void loginSucceedsAndWrongPasswordFails() throws Exception {
        String eposta = uniqueEmail("giris");
        register(eposta, "CUSTOMER", null);

        perform(post("/api/auth/login"), null, loginJson(eposta, PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(eposta));

        perform(post("/api/auth/login"), null, loginJson(eposta, "YanlisSifre1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-posta veya şifre hatalı."));
    }

    @Test
    void protectedEndpointsRequireValidToken() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Bu işlem için giriş yapmanız gerekiyor."));
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer sahte.token.degeri"))
                .andExpect(status().isUnauthorized());

        String token = register(uniqueEmail("oturum"), "CUSTOMER", null);
        perform(get("/api/users/me"), token, null).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void disabledUserLosesAccessEvenWithValidToken() throws Exception {
        String eposta = uniqueEmail("kapali");
        String token = register(eposta, "CUSTOMER", null);
        long kullaniciId = kullaniciRepository.findByEmail(eposta).orElseThrow().getId();

        perform(put("/api/admin/users/" + kullaniciId + "/enabled"), adminToken, "{\"value\":false}").andExpect(status().isOk());

        perform(get("/api/users/me"), token, null).andExpect(status().isForbidden());
        perform(post("/api/auth/login"), null, loginJson(eposta, PASSWORD)).andExpect(status().isForbidden());
    }

    @Test
    void seededCategoriesAreListedPublicly() throws Exception {
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItems("Elektrikçi", "Tesisatçı", "Boyacı", "Marangoz",
                        "Kombi Servisi", "Klima Servisi", "Temizlik", "Çilingir")));
        mvc.perform(get("/api/categories/" + electricId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Elektrikçi"));
    }

    @Test
    void onlyAdminManagesCategories() throws Exception {
        String musteri = register(uniqueEmail("katmusteri"), "CUSTOMER", null);
        String body = "{\"name\":\"Test Bahçıvan %s\",\"description\":\"Bahçe bakımı\"}".formatted(UUID.randomUUID());

        perform(post("/api/categories"), musteri, body).andExpect(status().isForbidden());
        String created = perform(post("/api/categories"), adminToken, body).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        perform(post("/api/categories"), adminToken, body).andExpect(status().isConflict());
        perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/categories/" + id),
                adminToken, null).andExpect(status().isNoContent());
        mvc.perform(get("/api/categories/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void providerProfileIsListedOnlyAfterApproval() throws Exception {
        Provider usta = createProvider(false);

        mvc.perform(get("/api/providers").param("categoryId", String.valueOf(electricId)))
                .andExpect(jsonPath("$.content[*].id", not(hasItem((int) usta.id))));
        mvc.perform(get("/api/providers/" + usta.id)).andExpect(status().isNotFound());

        approve(usta.id);

        mvc.perform(get("/api/providers").param("categoryId", String.valueOf(electricId)).param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", hasItem((int) usta.id)));
        mvc.perform(get("/api/providers").param("categoryId", String.valueOf(categoryIdByName("Çilingir"))).param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem((int) usta.id))));
        mvc.perform(get("/api/providers/" + usta.id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline").value("Elektrik Ustası"))
                .andExpect(jsonPath("$.categories[0].name").value("Elektrikçi"))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    void providerProfileRejectsNonHttpsPhoto() throws Exception {
        Provider usta = createProvider(false);
        perform(put("/api/providers/me"), usta.token, profileJson("javascript:alert(1)"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photoUrl").exists());
    }

    @Test
    void providerUploadsShowsAndDeletesPhoto() throws Exception {
        Provider usta = createProvider(true);
        String musteri = register(uniqueEmail("musteri"), "CUSTOMER", null);
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
        String photoPath = "/api/providers/" + usta.id + "/photo";

        uploadPhoto(null, jpeg).andExpect(status().isUnauthorized());
        uploadPhoto(musteri, jpeg).andExpect(status().isForbidden());
        uploadPhoto(usta.token, "<script>".getBytes()).andExpect(status().isBadRequest());
        byte[] tooLarge = java.util.Arrays.copyOf(jpeg, 500 * 1024 + 1);
        uploadPhoto(usta.token, tooLarge).andExpect(status().isBadRequest());
        perform(get(photoPath), null, null).andExpect(status().isNotFound());

        String body = uploadPhoto(usta.token, jpeg).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String photoUrl = JsonPath.read(body, "$.profile.photoUrl");
        assertThat(photoUrl).startsWith(photoPath + "?v=");
        entityManager.flush();
        entityManager.clear();
        byte[] shown = perform(get(photoPath), null, null).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(shown).isEqualTo(jpeg);

        perform(put("/api/providers/me"), usta.token, profileJson(photoUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.photoUrl").value(photoUrl));
        perform(get(photoPath), null, null).andExpect(status().isOk());

        perform(delete("/api/providers/me/photo"), usta.token, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.photoUrl").doesNotExist());
        perform(get(photoPath), null, null).andExpect(status().isNotFound());

        uploadPhoto(usta.token, jpeg).andExpect(status().isOk());
        perform(delete("/api/users/me"), usta.token, "{\"password\":\"" + PASSWORD + "\"}")
                .andExpect(status().isNoContent());
        perform(get(photoPath), null, null).andExpect(status().isNotFound());
    }

    private ResultActions uploadPhoto(String token, byte[] veri) throws Exception {
        return perform(put("/api/providers/me/photo").contentType(MediaType.IMAGE_JPEG).content(veri), token, null);
    }

    @Test
    void providerApplicationIsReviewedByAdmin() throws Exception {
        String eposta = uniqueEmail("basvuru");
        String token = register(eposta, "PROVIDER", "İstanbul");
        long id = ustaRepository.findByUserId(kullaniciRepository.findByEmail(eposta).orElseThrow().getId())
                .orElseThrow().getId();
        String musteri = register(uniqueEmail("musteri"), "CUSTOMER", null);
        String mine = "/api/providers/me/application";
        String certificate = "/api/providers/me/documents/MASTERY_CERTIFICATE";
        String adminDocument = "/api/admin/providers/" + id + "/documents/MASTERY_CERTIFICATE";
        String basvuru = """
                {"businessName":"Yıldız Elektrik","businessAddress":"Moda Cad. 1","taxNumber":"1234567890",
                 "experienceYears":8,"categoryIds":[%d]}""".formatted(electricId);
        byte[] pdf = "%PDF-1.4 test".getBytes();

        perform(get(mine), token, null).andExpect(jsonPath("$.status").value("NOT_SUBMITTED"));
        perform(put(mine), token, basvuru).andExpect(status().isBadRequest());
        perform(put(certificate).content(pdf), musteri, null).andExpect(status().isForbidden());
        perform(put(certificate).content("<html>"), token, null).andExpect(status().isBadRequest());
        perform(put(certificate).content(java.util.Arrays.copyOf(pdf, 900 * 1024 + 1)), token, null)
                .andExpect(status().isBadRequest());
        perform(put(certificate).content(pdf), token, null).andExpect(status().isOk());
        perform(put(mine), token, basvuru.replace("1234567890", "12345678901")).andExpect(status().isBadRequest());
        perform(put(mine), token, basvuru).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.documents[0].type").value("MASTERY_CERTIFICATE"));

        perform(get(adminDocument), null, null).andExpect(status().isUnauthorized());
        perform(get(adminDocument), musteri, null).andExpect(status().isForbidden());
        perform(get(adminDocument), token, null).andExpect(status().isForbidden());
        byte[] shown = perform(get(adminDocument), adminToken, null).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(shown).isEqualTo(pdf);
        perform(get("/api/admin/applications").param("size", "100"), adminToken, null)
                .andExpect(jsonPath("$.content[*].provider.profile.id", hasItem((int) id)));

        perform(put("/api/admin/providers/" + id + "/rejection"), token, "{\"reason\":\"x\"}").andExpect(status().isForbidden());
        perform(put("/api/admin/providers/" + id + "/rejection"), adminToken, "{\"reason\":\"Belge okunmuyor\"}")
                .andExpect(status().isOk());
        perform(get(mine), token, null)
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.reviewNote").value("Belge okunmuyor"));
        perform(get("/api/admin/applications").param("size", "100"), adminToken, null)
                .andExpect(jsonPath("$.content[*].provider.profile.id", not(hasItem((int) id))));

        perform(put(mine), token, basvuru).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(get("/api/providers/" + id)).andExpect(status().isNotFound());
        approve(id);
        perform(get(mine), token, null).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(get("/api/providers/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.businessAddress").doesNotExist());
        perform(put(certificate).content(pdf), token, null).andExpect(status().isConflict());

        perform(delete("/api/users/me"), token, "{\"password\":\"" + PASSWORD + "\"}").andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        perform(get(adminDocument), adminToken, null).andExpect(status().isNotFound());
        perform(get("/api/admin/providers/" + id + "/application"), adminToken, null)
                .andExpect(jsonPath("$.application.businessName").doesNotExist());
    }

    @Test
    void userUpdatesOwnNameAndPhone() throws Exception {
        String suffix = String.valueOf(System.nanoTime());
        String telefon = "05" + suffix.substring(suffix.length() - 9);
        String first = register(uniqueEmail("profil"), "CUSTOMER", null);
        String second = register(uniqueEmail("profil"), "CUSTOMER", null);
        String json = "{\"firstName\":\"Ayşe\",\"lastName\":\"Kaya\",\"phone\":\"" + telefon + "\"}";

        perform(put("/api/users/me"), null, json).andExpect(status().isUnauthorized());
        perform(put("/api/users/me"), first, json).andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ayşe"))
                .andExpect(jsonPath("$.phone").value(telefon));
        perform(put("/api/users/me"), first, json).andExpect(status().isOk());
        perform(put("/api/users/me"), second, json).andExpect(status().isConflict());
        perform(put("/api/users/me"), second, "{\"firstName\":\"\",\"lastName\":\"Kaya\"}").andExpect(status().isBadRequest());
    }

    @Test
    void bookingLifecycleWithOwnershipAndCancellation() throws Exception {
        Provider usta = createProvider(true);
        String musteri = register(uniqueEmail("randevu"), "CUSTOMER", null);
        String otherCustomer = register(uniqueEmail("baska"), "CUSTOMER", null);
        LocalDateTime when = futureSlot(3);

        long before = randevuRepository.count();
        String created = perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, when))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.provider.phone").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        long randevuId = ((Number) JsonPath.read(created, "$.id")).longValue();
        assertThat(randevuRepository.count()).isEqualTo(before + 1);
        assertThat(randevuRepository.findById(randevuId)).hasValueSatisfying(b -> {
            assertThat(b.getAddressLine()).isEqualTo("Test Sok. No:1");
            assertThat(b.getCustomer().getEmail()).startsWith("randevu");
        });

        perform(get("/api/bookings/provider"), usta.token, null)
                .andExpect(jsonPath("$.content[0].id").value(randevuId))
                .andExpect(jsonPath("$.content[0].address.addressLine").doesNotExist());

        perform(get("/api/bookings/my"), musteri, null).andExpect(jsonPath("$.content[0].id").value(randevuId));
        perform(get("/api/bookings/my"), otherCustomer, null).andExpect(jsonPath("$.totalElements").value(0));
        perform(get("/api/bookings/" + randevuId), otherCustomer, null).andExpect(status().isForbidden());
        perform(put("/api/bookings/" + randevuId + "/cancel"), otherCustomer, "{}").andExpect(status().isForbidden());

        perform(put("/api/bookings/" + randevuId + "/cancel"), musteri, "{\"reason\":\"Planım değişti\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        perform(put("/api/bookings/" + randevuId + "/cancel"), musteri, "{}").andExpect(status().isConflict());
    }

    @Test
    void bookingValidatesTimeConflictsAndRoles() throws Exception {
        Provider usta = createProvider(true);
        String musteri = register(uniqueEmail("cakisma"), "CUSTOMER", null);
        LocalDateTime when = futureSlot(4);

        perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, LocalDateTime.now().minusDays(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.scheduledAt").exists());

        perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, when)).andExpect(status().isCreated());
        perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, when.plusHours(1)))
                .andExpect(status().isConflict());
        perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, when.plusHours(3)))
                .andExpect(status().isCreated());

        perform(post("/api/bookings"), musteri, bookingJson(usta.id, categoryIdByName("Çilingir"), when.plusDays(1)))
                .andExpect(status().isBadRequest());
        perform(post("/api/bookings"), usta.token, bookingJson(usta.id, electricId, when.plusDays(2)))
                .andExpect(status().isForbidden());
    }

    @Test
    void reviewOnlyForOwnCompletedBookingAndOnlyOnce() throws Exception {
        Provider usta = createProvider(true);
        String musteri = register(uniqueEmail("degerlendir"), "CUSTOMER", null);
        String stranger = register(uniqueEmail("yabanci"), "CUSTOMER", null);
        String created = perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, futureSlot(5)))
                .andReturn().getResponse().getContentAsString();
        long randevuId = ((Number) JsonPath.read(created, "$.id")).longValue();

        perform(post("/api/reviews"), musteri, reviewJson(randevuId, 5, "Harika")).andExpect(status().isConflict());
        perform(put("/api/bookings/" + randevuId + "/status"), musteri, "{\"status\":\"CONFIRMED\"}").andExpect(status().isForbidden());
        perform(put("/api/bookings/" + randevuId + "/status"), usta.token, "{\"status\":\"COMPLETED\"}").andExpect(status().isConflict());
        perform(put("/api/bookings/" + randevuId + "/status"), usta.token, "{\"status\":\"CONFIRMED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address.addressLine").value("Test Sok. No:1"));
        perform(put("/api/bookings/" + randevuId + "/status"), usta.token, "{\"status\":\"COMPLETED\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));

        perform(post("/api/reviews"), stranger, reviewJson(randevuId, 1, "Kötü")).andExpect(status().isForbidden());
        perform(post("/api/reviews"), musteri, reviewJson(randevuId, 6, "Harika")).andExpect(status().isBadRequest());
        perform(post("/api/reviews"), musteri, reviewJson(randevuId, 4, "Detaylar için www.reklam.com"))
                .andExpect(status().isBadRequest());
        perform(post("/api/reviews"), musteri, reviewJson(randevuId, 4, "Zamanında geldi, temiz çalıştı."))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Test K."));
        perform(post("/api/reviews"), musteri, reviewJson(randevuId, 5, "Tekrar")).andExpect(status().isConflict());

        mvc.perform(get("/api/providers/" + usta.id))
                .andExpect(jsonPath("$.reviewCount").value(1))
                .andExpect(jsonPath("$.averageRating").value(4.0));
        mvc.perform(get("/api/providers/" + usta.id + "/reviews"))
                .andExpect(jsonPath("$.content[0].comment").value("Zamanında geldi, temiz çalıştı."));
        perform(get("/api/bookings/my"), musteri, null).andExpect(jsonPath("$.content[0].reviewed").value(true));
    }

    @Test
    void nonAdminsCannotReachAdminEndpoints() throws Exception {
        String musteri = register(uniqueEmail("yetkisiz"), "CUSTOMER", null);
        Provider usta = createProvider(false);

        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
        perform(get("/api/admin/stats"), musteri, null).andExpect(status().isForbidden());
        perform(get("/api/admin/users"), usta.token, null).andExpect(status().isForbidden());
        perform(put("/api/admin/providers/" + usta.id + "/approval"), usta.token, "{\"value\":true}")
                .andExpect(status().isForbidden());
        perform(get("/api/providers/me"), musteri, null).andExpect(status().isForbidden());

        perform(get("/api/admin/stats"), adminToken, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").isNumber())
                .andExpect(jsonPath("$.bookingsByStatus.PENDING").isNumber());
        perform(get("/api/admin/providers").param("approved", "false"), adminToken, null)
                .andExpect(jsonPath("$.content[*].profile.id", hasItem((int) usta.id)));
    }

    @Test
    void customerCanDeleteOwnAccountAndPersonalDataIsAnonymized() throws Exception {
        Provider usta = createProvider(true);
        String eposta = uniqueEmail("silinecek");
        String musteri = register(eposta, "CUSTOMER", null);
        long kullaniciId = kullaniciRepository.findByEmail(eposta).orElseThrow().getId();
        String created = perform(post("/api/bookings"), musteri, bookingJson(usta.id, electricId, futureSlot(6)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long randevuId = ((Number) JsonPath.read(created, "$.id")).longValue();

        mvc.perform(delete("/api/users/me").contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        perform(delete("/api/users/me"), musteri, "{\"password\":\"Yanlis1234\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
        perform(delete("/api/users/me"), musteri, "{}").andExpect(status().isBadRequest());
        perform(delete("/api/users/me"), adminToken, "{\"password\":\"" + PASSWORD + "\"}").andExpect(status().isForbidden());

        perform(delete("/api/users/me"), musteri, "{\"password\":\"" + PASSWORD + "\"}").andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        Kullanici deleted = kullaniciRepository.findById(kullaniciId).orElseThrow();
        assertThat(deleted.getEmail()).doesNotContain("silinecek").endsWith("@silindi.invalid");
        assertThat(deleted.getFirstName()).isEqualTo("Silinmiş");
        assertThat(deleted.getPhone()).isNull();
        assertThat(deleted.isEnabled()).isFalse();
        assertThat(randevuRepository.findById(randevuId)).hasValueSatisfying(b -> {
            assertThat(b.getStatus().name()).isEqualTo("CANCELLED");
            assertThat(b.getAddressLine()).isEqualTo("Hesap silindi");
        });

        perform(get("/api/users/me"), musteri, null).andExpect(status().isForbidden());
        perform(post("/api/auth/login"), null, loginJson(eposta, PASSWORD)).andExpect(status().isUnauthorized());
        register(eposta, "CUSTOMER", null);
    }

    private record Provider(long id, String token) {
    }

    private Provider createProvider(boolean onayli) throws Exception {
        String eposta = uniqueEmail("usta");
        String token = register(eposta, "PROVIDER", "İstanbul");
        long ustaId = ustaRepository.findByUserId(kullaniciRepository.findByEmail(eposta).orElseThrow().getId())
                .orElseThrow().getId();
        perform(put("/api/providers/me"), token, profileJson("https://images.unsplash.com/photo-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(false));
        if (onayli) {
            approve(ustaId);
        }
        return new Provider(ustaId, token);
    }

    private void approve(long ustaId) throws Exception {
        perform(put("/api/admin/providers/" + ustaId + "/approval"), adminToken, "{\"value\":true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true));
    }

    private String register(String eposta, String role, String il) throws Exception {
        String body = perform(post("/api/auth/register"), null, registerJson(eposta, role, il))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String login(String eposta, String sifre) throws Exception {
        String body = perform(post("/api/auth/login"), null, loginJson(eposta, sifre))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private long categoryIdByName(String name) throws Exception {
        String body = mvc.perform(get("/api/categories")).andReturn().getResponse().getContentAsString();
        Number id = JsonPath.<java.util.List<Number>>read(body, "$[?(@.name == '" + name + "')].id").getFirst();
        return id.longValue();
    }

    private ResultActions perform(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder istek,
                                  String token, String json) throws Exception {
        if (token != null) {
            istek.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            istek.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(istek);
    }

    private static LocalDateTime futureSlot(int daysAhead) {
        return LocalDateTime.now().plusDays(daysAhead).withHour(10).truncatedTo(ChronoUnit.HOURS);
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@test.local";
    }

    private static String registerJson(String eposta, String role, String il) {
        return """
                {"firstName":"Test","lastName":"Kullanıcı","email":"%s","password":"%s","role":"%s"%s}"""
                .formatted(eposta, PASSWORD, role, il == null ? "" : ",\"city\":\"" + il + "\"");
    }

    private static String loginJson(String eposta, String sifre) {
        return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(eposta, sifre);
    }

    private String profileJson(String photoUrl) {
        return """
                {"headline":"Elektrik Ustası","photoUrl":"%s","bio":"Test ustası","experienceYears":10,
                 "city":"İstanbul","district":"Kadıköy","available":true,"categoryIds":[%d]}"""
                .formatted(photoUrl, electricId);
    }

    private static String bookingJson(long ustaId, long kategoriId, LocalDateTime at) {
        return """
                {"providerId":%d,"categoryId":%d,"scheduledAt":"%s","city":"İstanbul","district":"Kadıköy",
                 "addressLine":"Test Sok. No:1","description":"Priz çalışmıyor"}"""
                .formatted(ustaId, kategoriId, at.truncatedTo(ChronoUnit.MINUTES));
    }

    private static String reviewJson(long randevuId, int rating, String yorumMetni) {
        return "{\"bookingId\":%d,\"rating\":%d,\"comment\":\"%s\"}".formatted(randevuId, rating, yorumMetni);
    }
}
