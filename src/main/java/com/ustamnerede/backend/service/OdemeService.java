package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.UcretKalemiIstegi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.OdemeBaslatmaCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.dto.response.OdemeAyarCevabi;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.RandevuUcretKalemi;
import com.ustamnerede.backend.entity.Odeme;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.OdemeYontemi;
import com.ustamnerede.backend.entity.enums.OdemeKayitDurumu;
import com.ustamnerede.backend.entity.enums.OdemeDurumu;
import com.ustamnerede.backend.entity.enums.OdemeTuru;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.mapper.DtoMapper.Goruntuleyen;
import com.ustamnerede.backend.payment.OdemeSaglayici;
import com.ustamnerede.backend.payment.OdemeSaglayici.CheckoutResult;
import com.ustamnerede.backend.payment.OdemeSaglayici.ChargeResult;
import com.ustamnerede.backend.payment.OdemeSaglayici.CheckoutSession;
import com.ustamnerede.backend.payment.OdemeSaglayici.PaymentOrder;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.OdemeRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class OdemeService {

    private static final Sort YENIDEN_ESKIYE = Sort.by(Sort.Order.desc("priceSubmittedAt"), Sort.Order.desc("id"));

    private final RandevuRepository randevuRepository;
    private final OdemeRepository odemeRepository;
    private final AktifKullaniciService aktifKullaniciService;
    private final OdemeSaglayici odemeSaglayici;
    private final AppProperties ayarlar;
    private final Clock saat;

    public record IstemciBilgisi(String ip, String baseUrl) {
    }

    public OdemeAyarCevabi ayarlar() {
        AppProperties.Payment settings = ayarlar.payment();
        return new OdemeAyarCevabi(settings.enabled(), settings.depositAmount(), settings.approvalHours());
    }

    public boolean odemeAcikMi() {
        return ayarlar.payment().enabled();
    }

    public void yeniRandevuyuHazirla(Randevu randevu, Kullanici musteri, Boolean termsAccepted) {
        if (!odemeAcikMi()) {
            return;
        }
        if (!Boolean.TRUE.equals(termsAccepted)) {
            throw ApiHatasi.gecersizIstek("paymentTermsAccepted",
                    "Devam etmek için kapora ve ödeme koşullarını kabul etmelisiniz.");
        }
        if (randevuRepository.existsByCustomerIdAndPaymentStatus(musteri.getId(), OdemeDurumu.CHARGE_FAILED)) {
            throw ApiHatasi.cakisma("Ödenmemiş bir hizmet bedeliniz var. Yeni randevu almadan önce lütfen onu ödeyin.");
        }
        randevu.setPaymentStatus(OdemeDurumu.DEPOSIT_PENDING);
        randevu.setDepositAmount(paraYuvarla(ayarlar.payment().depositAmount()));
    }

    public void kaporaKontrolu(Randevu randevu) {
        if (randevu.getPaymentStatus() == OdemeDurumu.DEPOSIT_PENDING) {
            throw ApiHatasi.cakisma("Müşterinin kaporayı ödemesi bekleniyor. Kapora ödenince randevuyu onaylayabilirsiniz.");
        }
    }

    public void kaporayiIadeEt(Randevu randevu) {
        if (randevu.getPaymentStatus() != OdemeDurumu.DEPOSIT_PAID) {
            return;
        }
        Odeme kapora = odemeRepository.findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(
                        randevu.getId(), OdemeTuru.DEPOSIT, OdemeKayitDurumu.SUCCESS)
                .orElseThrow(() -> new IllegalStateException("Kapora ödemesi bulunamadı: randevu " + randevu.getId()));
        ChargeResult sonuc = odemeSaglayici.iadeEt(kapora.getIyzicoPaymentId(), kapora.getClientIp());
        if (!sonuc.success()) {
            throw ApiHatasi.cakisma("Kapora iadesi yapılamadı: " + sonuc.errorMessage() + " Lütfen biraz sonra tekrar deneyin.");
        }
        kapora.setStatus(OdemeKayitDurumu.REFUNDED);
        randevu.setPaymentStatus(OdemeDurumu.REFUNDED);
        randevu.setPaymentNote("Kapora iade edildi.");
    }

    public void ucretGir(Randevu randevu, List<UcretKalemiIstegi> kalemler) {
        if (randevu.getPaymentStatus() == OdemeDurumu.NOT_REQUIRED) {
            return;
        }
        if (randevu.getPaymentStatus() != OdemeDurumu.DEPOSIT_PAID) {
            throw ApiHatasi.cakisma("Bu randevu için ücret girilemez (ödeme durumu: %s)."
                    .formatted(durumAdi(randevu.getPaymentStatus())));
        }
        kalemleriDegistir(randevu, kalemler);
        LocalDateTime simdi = LocalDateTime.now(saat);
        randevu.setPriceSubmittedAt(simdi);
        if (randevu.kalanTutar().signum() == 0) {
            odendiYap(randevu, simdi);
            return;
        }
        randevu.setPaymentStatus(OdemeDurumu.AWAITING_APPROVAL);
        LocalDateTime approvalStart = randevu.getScheduledAt().isAfter(simdi) ? randevu.getScheduledAt() : simdi;
        randevu.setChargeDueAt(approvalStart.plusHours(ayarlar.payment().approvalHours()));
        randevu.setPaymentNote(null);
    }

    @Transactional
    public OdemeBaslatmaCevabi kaporaOde(Long randevuId, IstemciBilgisi istemci) {
        Randevu randevu = randevumuKilitle(randevuId);
        if (randevu.getPaymentStatus() != OdemeDurumu.DEPOSIT_PENDING) {
            throw ApiHatasi.cakisma("Bu randevunun kaporası ödenmiş ya da ödeme gerekmiyor.");
        }
        if (!RandevuDurumu.ACTIVE.contains(randevu.getStatus())) {
            throw ApiHatasi.cakisma("İptal edilmiş veya reddedilmiş bir randevu için ödeme yapılamaz.");
        }
        return odemeFormuBaslat(randevu, OdemeTuru.DEPOSIT, randevu.getDepositAmount(), istemci);
    }

    @Transactional
    public OdemeBaslatmaCevabi kalaniOde(Long randevuId, IstemciBilgisi istemci) {
        Randevu randevu = randevumuKilitle(randevuId);
        if (!EnumSet.of(OdemeDurumu.AWAITING_APPROVAL, OdemeDurumu.CHARGE_FAILED).contains(randevu.getPaymentStatus())) {
            throw ApiHatasi.cakisma("Bu randevu için ödenecek bir tutar yok.");
        }
        return odemeFormuBaslat(randevu, OdemeTuru.REMAINING, randevu.kalanTutar(), istemci);
    }

    @Transactional
    public RandevuCevabi ucretiOnayla(Long randevuId) {
        Randevu randevu = randevumuKilitle(randevuId);
        if (randevu.getPaymentStatus() != OdemeDurumu.AWAITING_APPROVAL) {
            throw ApiHatasi.cakisma("Onay bekleyen bir ücret yok.");
        }
        kalaniTahsilEt(randevu);
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.CUSTOMER, false);
    }

    @Transactional
    public RandevuCevabi itirazEt(Long randevuId, String neden) {
        Randevu randevu = randevumuKilitle(randevuId);
        if (randevu.getPaymentStatus() != OdemeDurumu.AWAITING_APPROVAL) {
            throw ApiHatasi.cakisma("Yalnızca onay bekleyen bir ücrete itiraz edilebilir.");
        }
        randevu.setPaymentStatus(OdemeDurumu.DISPUTED);
        randevu.setChargeDueAt(null);
        randevu.setPaymentNote(GirdiDuzenleyici.metinDuzenle(neden));
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.CUSTOMER, false);
    }

    @Transactional
    public String odemeSonucu(String conversationId, String token) {
        Odeme odeme = odemeRepository.findByConversationId(conversationId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Ödeme kaydı bulunamadı."));
        Randevu randevu = randevuRepository.kilitleyerekGetir(odeme.getBooking().getId()).orElseThrow();

        if (odeme.getStatus() != OdemeKayitDurumu.INITIATED) {
            return sonucAdresi(randevu, odeme);
        }
        if (token == null || !token.equals(odeme.getCheckoutToken())) {
            throw ApiHatasi.gecersizIstek("Geçersiz ödeme dönüşü.");
        }

        CheckoutResult sonuc = odemeSaglayici.odemeSonucuSor(token, conversationId);
        LocalDateTime simdi = LocalDateTime.now(saat);
        String beklenenSepet = sepetNo(randevu, odeme);
        boolean gecerli = sonuc.success()
                && beklenenSepet.equals(sonuc.basketId())
                && sonuc.paidPrice() != null && sonuc.paidPrice().compareTo(odeme.getAmount()) == 0;
        if (sonuc.success() && !gecerli) {
            log.error("iyzico ödemesi kayıtla eşleşmedi: ödeme {}, sepet {} / {}, tutar {} / {}", odeme.getId(),
                    sonuc.basketId(), beklenenSepet, sonuc.paidPrice(), odeme.getAmount());
        }
        if (!gecerli) {
            odeme.setStatus(OdemeKayitDurumu.FAILED);
            odeme.setErrorMessage(kisalt(sonuc.success() ? "Ödeme bilgileri eşleşmedi." : sonuc.errorMessage()));
            odeme.setCompletedAt(simdi);
            return sonucAdresi(randevu, odeme);
        }

        odeme.setStatus(OdemeKayitDurumu.SUCCESS);
        odeme.setIyzicoPaymentId(sonuc.paymentId());
        odeme.setCompletedAt(simdi);

        if (odeme.getType() == OdemeTuru.DEPOSIT) {
            kaporayiIsle(randevu, sonuc);
        } else {
            odendiYap(randevu, simdi);
        }
        return sonucAdresi(randevu, odeme);
    }

    @Transactional
    public void suresiDolduysaTahsilEt(Long randevuId) {
        Randevu randevu = randevuRepository.kilitleyerekGetir(randevuId).orElse(null);
        LocalDateTime simdi = LocalDateTime.now(saat);
        if (randevu == null || randevu.getPaymentStatus() != OdemeDurumu.AWAITING_APPROVAL
                || randevu.getChargeDueAt() == null || randevu.getChargeDueAt().isAfter(simdi)) {
            return;
        }
        log.info("Onay süresi doldu, kalan tutar kayıtlı karttan çekiliyor: randevu {}", randevuId);
        kalaniTahsilEt(randevu);
    }

    @Transactional(readOnly = true)
    public List<Long> suresiDolanRandevular() {
        return randevuRepository.suresiDolanlariBul(OdemeDurumu.AWAITING_APPROVAL, LocalDateTime.now(saat));
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<RandevuCevabi> odemeSorunlari(int sayfa, int boyut) {
        var randevular = randevuRepository.odemeSorunlari(
                EnumSet.of(OdemeDurumu.DISPUTED, OdemeDurumu.CHARGE_FAILED), Sayfalama.sayfaAyari(sayfa, boyut, YENIDEN_ESKIYE));
        return SayfaCevabi.of(randevular, randevu -> DtoMapper.randevuCevabi(randevu, Goruntuleyen.ADMIN, false));
    }

    @Transactional
    public RandevuCevabi itirazCoz(Long randevuId, List<UcretKalemiIstegi> kalemler) {
        Randevu randevu = randevuRepository.kilitleyerekGetir(randevuId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Randevu bulunamadı."));
        if (randevu.getPaymentStatus() != OdemeDurumu.DISPUTED) {
            throw ApiHatasi.cakisma("Bu randevuda itiraz edilmiş bir ücret yok.");
        }
        if (kalemler != null && !kalemler.isEmpty()) {
            kalemleriDegistir(randevu, kalemler);
        }
        kalaniTahsilEt(randevu);
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.ADMIN, false);
    }

    private OdemeBaslatmaCevabi odemeFormuBaslat(Randevu randevu, OdemeTuru tur, BigDecimal tutar, IstemciBilgisi istemci) {
        Kullanici musteri = randevu.getCustomer();
        Odeme odeme = yeniOdemeKaydi(randevu, tur, OdemeYontemi.CHECKOUT_FORM, tutar, istemci.ip());
        String callbackUrl = sonSlashSil(istemci.baseUrl()) + "/api/payments/callback/" + odeme.getConversationId();

        CheckoutSession session = odemeSaglayici.odemeFormuBaslat(siparisHazirla(randevu, odeme), callbackUrl);
        if (!session.success()) {
            throw new ApiHatasi(org.springframework.http.HttpStatus.BAD_GATEWAY,
                    "Ödeme sayfası açılamadı: " + session.errorMessage());
        }
        odeme.setCheckoutToken(session.token());
        odemeRepository.save(odeme);
        log.info("iyzico ödeme formu başlatıldı: randevu {}, {} {} TL, müşteri {}",
                randevu.getId(), tur, tutar, musteri.getId());
        return new OdemeBaslatmaCevabi(randevu.getId(), tur, tutar, session.checkoutFormContent(), session.paymentPageUrl());
    }

    private void kalaniTahsilEt(Randevu randevu) {
        LocalDateTime simdi = LocalDateTime.now(saat);
        BigDecimal kalan = randevu.kalanTutar();
        randevu.setChargeDueAt(null);
        if (kalan.signum() == 0) {
            odendiYap(randevu, simdi);
            return;
        }
        String cardUserKey = randevu.getCustomer().getIyzicoCardUserKey();
        if (cardUserKey == null || randevu.getCardToken() == null) {
            randevu.setPaymentStatus(OdemeDurumu.CHARGE_FAILED);
            randevu.setPaymentNote("Kayıtlı kart bulunamadı. Kalan tutarı ödeme formuyla ödeyebilirsiniz.");
            return;
        }

        String ip = odemeRepository.findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(
                        randevu.getId(), OdemeTuru.DEPOSIT, OdemeKayitDurumu.SUCCESS)
                .map(Odeme::getClientIp).orElse(null);
        Odeme odeme = yeniOdemeKaydi(randevu, OdemeTuru.REMAINING, OdemeYontemi.SAVED_CARD, kalan, ip);
        ChargeResult sonuc = odemeSaglayici.kayitliKarttanCek(siparisHazirla(randevu, odeme), cardUserKey, randevu.getCardToken());
        odeme.setCompletedAt(simdi);
        if (sonuc.success()) {
            odeme.setStatus(OdemeKayitDurumu.SUCCESS);
            odeme.setIyzicoPaymentId(sonuc.paymentId());
            odendiYap(randevu, simdi);
        } else {
            odeme.setStatus(OdemeKayitDurumu.FAILED);
            odeme.setErrorMessage(kisalt(sonuc.errorMessage()));
            randevu.setPaymentStatus(OdemeDurumu.CHARGE_FAILED);
            randevu.setPaymentNote(kisalt("Kayıtlı karttan çekilemedi: " + sonuc.errorMessage()
                    + " Kalan tutarı ödeme formuyla ödeyebilirsiniz."));
        }
        odemeRepository.save(odeme);
    }

    private void kaporayiIsle(Randevu randevu, CheckoutResult sonuc) {
        if (sonuc.cardUserKey() != null && sonuc.cardToken() != null) {
            randevu.getCustomer().setIyzicoCardUserKey(sonuc.cardUserKey());
            randevu.setCardToken(sonuc.cardToken());
        }
        if (!RandevuDurumu.ACTIVE.contains(randevu.getStatus())) {
            randevu.setPaymentStatus(OdemeDurumu.DEPOSIT_PAID);
            odemeRepository.flush();
            try {
                kaporayiIadeEt(randevu);
            } catch (ApiHatasi e) {
                randevu.setPaymentNote("Randevu iptal edildiği için kapora iade edilecek; otomatik iade başarısız oldu.");
                log.error("Kapora iadesi başarısız: randevu {}", randevu.getId());
            }
            return;
        }
        randevu.setPaymentStatus(OdemeDurumu.DEPOSIT_PAID);
        randevu.setPaymentNote(randevu.getCardToken() == null
                ? "Kart kaydedilmedi: iş bitince kalan tutarı ödeme formuyla ödemeniz gerekecek." : null);
    }

    private void kalemleriDegistir(Randevu randevu, List<UcretKalemiIstegi> kalemler) {
        if (kalemler == null || kalemler.isEmpty()) {
            throw ApiHatasi.gecersizIstek("items", "En az bir ücret kalemi girin (ör. İşçilik).");
        }
        BigDecimal total = kalemler.stream().map(i -> paraYuvarla(i.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal kapora = randevu.getDepositAmount() == null ? BigDecimal.ZERO : randevu.getDepositAmount();
        if (total.compareTo(kapora) < 0) {
            throw ApiHatasi.gecersizIstek("items",
                    "Toplam ücret (%s TL) alınan kaporadan (%s TL) az olamaz.".formatted(total, kapora));
        }
        randevu.getPriceItems().clear();
        randevuRepository.flush();
        int position = 0;
        for (UcretKalemiIstegi istek : kalemler) {
            RandevuUcretKalemi kalem = new RandevuUcretKalemi();
            kalem.setBooking(randevu);
            kalem.setPosition(position++);
            kalem.setDescription(istek.description().trim());
            kalem.setAmount(paraYuvarla(istek.amount()));
            randevu.getPriceItems().add(kalem);
        }
        randevu.setTotalAmount(total);
    }

    private Odeme yeniOdemeKaydi(Randevu randevu, OdemeTuru tur, OdemeYontemi method, BigDecimal tutar, String ip) {
        Odeme odeme = new Odeme();
        odeme.setBooking(randevu);
        odeme.setType(tur);
        odeme.setMethod(method);
        odeme.setAmount(paraYuvarla(tutar));
        odeme.setConversationId(UUID.randomUUID().toString());
        odeme.setClientIp(ip);
        return odemeRepository.save(odeme);
    }

    private static PaymentOrder siparisHazirla(Randevu randevu, Odeme odeme) {
        Kullanici musteri = randevu.getCustomer();
        String kalem = (odeme.getType() == OdemeTuru.DEPOSIT ? "Kapora" : "Hizmet bedeli")
                + " - " + randevu.getCategory().getName() + " (Randevu #" + randevu.getId() + ")";
        var buyer = new OdemeSaglayici.Buyer(musteri.getId(), musteri.getFirstName(), musteri.getLastName(),
                musteri.getEmail(), musteri.getPhone(), randevu.getAddressCity(), randevu.getAddressDistrict(),
                randevu.getAddressLine());
        return new PaymentOrder(odeme.getConversationId(), sepetNo(randevu, odeme),
                odeme.getAmount(), kalem, buyer, odeme.getClientIp(), musteri.getIyzicoCardUserKey());
    }

    private static String sepetNo(Randevu randevu, Odeme odeme) {
        return "RANDEVU-" + randevu.getId() + "-" + odeme.getId();
    }

    private void odendiYap(Randevu randevu, LocalDateTime simdi) {
        randevu.setPaymentStatus(OdemeDurumu.PAID);
        randevu.setPaidAt(simdi);
        randevu.setChargeDueAt(null);
        randevu.setPaymentNote(null);
    }

    private Randevu randevumuKilitle(Long randevuId) {
        if (!odemeAcikMi()) {
            throw ApiHatasi.cakisma("Ödeme altyapısı şu anda kapalı.");
        }
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        Randevu randevu = randevuRepository.kilitleyerekGetir(randevuId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Randevu bulunamadı."));
        if (!randevu.getCustomer().getId().equals(musteri.getId())) {
            throw ApiHatasi.yetkiYok("Bu randevu size ait değil.");
        }
        return randevu;
    }

    private static String sonucAdresi(Randevu randevu, Odeme odeme) {
        boolean ok = odeme.getStatus() == OdemeKayitDurumu.SUCCESS;
        String path = "/odeme-sonuc?durum=" + (ok ? "basarili" : "basarisiz")
                + "&randevu=" + randevu.getId()
                + "&tur=" + (odeme.getType() == OdemeTuru.DEPOSIT ? "kapora" : "kalan");
        if (!ok && odeme.getErrorMessage() != null) {
            path += "&mesaj=" + URLEncoder.encode(odeme.getErrorMessage(), StandardCharsets.UTF_8);
        }
        return path;
    }

    static String durumAdi(OdemeDurumu durum) {
        return switch (durum) {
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

    private static BigDecimal paraYuvarla(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static String sonSlashSil(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static String kisalt(String text) {
        if (text == null) {
            return null;
        }
        return text.length() <= 500 ? text : text.substring(0, 500);
    }
}
