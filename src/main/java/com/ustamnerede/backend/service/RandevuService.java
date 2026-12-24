package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.RandevuIptalIstegi;
import com.ustamnerede.backend.dto.request.RandevuOlusturmaIstegi;
import com.ustamnerede.backend.dto.request.RandevuDurumIstegi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.mapper.DtoMapper.Viewer;
import com.ustamnerede.backend.repository.AdresRepository;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.YorumRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RandevuService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("scheduledAt"), Sort.Order.desc("id"));
    private static final Set<RandevuDurumu> PROVIDER_TARGETS =
            EnumSet.of(RandevuDurumu.CONFIRMED, RandevuDurumu.REJECTED, RandevuDurumu.COMPLETED);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr"));

    private final RandevuRepository randevuRepository;
    private final UstaRepository ustaRepository;
    private final AdresRepository adresRepository;
    private final YorumRepository yorumRepository;
    private final AktifKullaniciService aktifKullaniciService;
    private final AppProperties ayarlar;
    private final OdemeService odemeService;
    private final Clock saat;

    @Transactional
    public RandevuCevabi randevuOlustur(RandevuOlusturmaIstegi istek) {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        LocalDateTime simdi = LocalDateTime.now(saat);
        LocalDateTime randevuZamani = istek.scheduledAt();

        if (!randevuZamani.isAfter(simdi)) {
            throw ApiHatasi.gecersizIstek("scheduledAt", "Geçmiş bir tarih veya saat için randevu oluşturulamaz.");
        }
        if (randevuZamani.isAfter(simdi.plusDays(ayarlar.booking().maxDaysAhead()))) {
            throw ApiHatasi.gecersizIstek("scheduledAt",
                    "En fazla %d gün sonrası için randevu alınabilir.".formatted(ayarlar.booking().maxDaysAhead()));
        }

        Usta usta = ustaRepository.kilitleyerekGetir(istek.providerId())
                .filter(p -> p.isApproved() && p.getUser().isEnabled())
                .orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı."));
        if (usta.getUser().getId().equals(musteri.getId())) {
            throw ApiHatasi.gecersizIstek("Kendinize randevu oluşturamazsınız.");
        }
        if (!usta.isAvailable()) {
            throw ApiHatasi.cakisma("Bu usta şu anda yeni randevu kabul etmiyor.");
        }
        Kategori kategori = usta.getCategories().stream()
                .filter(c -> c.getId().equals(istek.categoryId()) && c.isActive())
                .findFirst()
                .orElseThrow(() -> ApiHatasi.gecersizIstek("categoryId", "Seçilen hizmet bu ustanın kategorileri arasında değil."));

        cakismaKontrolu(usta, randevuZamani, RandevuDurumu.ACTIVE, null);

        Randevu randevu = new Randevu();
        randevu.setCustomer(musteri);
        randevu.setProvider(usta);
        randevu.setCategory(kategori);
        randevu.adresiKopyala(adresBulVeyaOlustur(musteri, istek));
        randevu.setScheduledAt(randevuZamani);
        randevu.setDescription(istek.description().trim());
        randevu.setStatus(RandevuDurumu.PENDING);
        odemeService.yeniRandevuyuHazirla(randevu, musteri, istek.paymentTermsAccepted());
        randevuRepository.saveAndFlush(randevu);
        return DtoMapper.randevuCevabi(randevu, Viewer.CUSTOMER, false);
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<RandevuCevabi> randevularim(int sayfa, int boyut) {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        return sayfayaCevir(randevuRepository.findAllByCustomerId(musteri.getId(), Sayfalama.sayfaAyari(sayfa, boyut, NEWEST_FIRST)), Viewer.CUSTOMER);
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<RandevuCevabi> ustaRandevulari(RandevuDurumu durum, int sayfa, int boyut) {
        Usta usta = aktifKullaniciService.ustaProfiliGetir();
        var pageable = Sayfalama.sayfaAyari(sayfa, boyut, NEWEST_FIRST);
        Page<Randevu> randevular = durum == null
                ? randevuRepository.findAllByProviderId(usta.getId(), pageable)
                : randevuRepository.findAllByProviderIdAndStatus(usta.getId(), durum, pageable);
        return sayfayaCevir(randevular, Viewer.PROVIDER);
    }

    @Transactional(readOnly = true)
    public RandevuCevabi randevuGetir(Long id) {
        Kullanici kullanici = aktifKullaniciService.kullaniciGetir();
        Randevu randevu = randevuBul(id);
        Viewer viewer = goruntuleyenKim(randevu, kullanici);
        return DtoMapper.randevuCevabi(randevu, viewer, yorumRepository.existsByBookingId(randevu.getId()));
    }

    @Transactional
    public RandevuCevabi durumGuncelle(Long id, RandevuDurumIstegi istek) {
        Usta ben = aktifKullaniciService.ustaProfiliGetir();
        Randevu randevu = randevuBul(id);
        if (!randevu.getProvider().getId().equals(ben.getId())) {
            throw ApiHatasi.yetkiYok("Bu randevu size ait değil.");
        }
        RandevuDurumu hedefDurum = istek.status();
        if (!PROVIDER_TARGETS.contains(hedefDurum)) {
            throw ApiHatasi.gecersizIstek("status", "Usta randevuyu yalnızca onaylayabilir, reddedebilir veya tamamlandı olarak işaretleyebilir.");
        }
        durumGecisiKontrolu(randevu, hedefDurum);
        LocalDateTime simdi = LocalDateTime.now(saat);

        switch (hedefDurum) {
            case CONFIRMED -> {
                if (!randevu.getScheduledAt().isAfter(simdi)) {
                    throw ApiHatasi.cakisma("Saati geçmiş bir randevu onaylanamaz.");
                }
                odemeService.kaporaKontrolu(randevu);
                ustaRepository.kilitleyerekGetir(ben.getId());
                cakismaKontrolu(ben, randevu.getScheduledAt(), EnumSet.of(RandevuDurumu.CONFIRMED), randevu.getId());
            }
            case REJECTED -> {
                odemeService.kaporayiIadeEt(randevu);
                randevu.setCancelReason(GirdiDuzenleyici.metinDuzenle(istek.reason()));
            }
            case COMPLETED -> {
                odemeService.ucretGir(randevu, istek.items());
                randevu.setCompletedAt(simdi);
            }
            default -> throw new IllegalStateException("Beklenmeyen durum: " + hedefDurum);
        }
        randevu.setStatus(hedefDurum);
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Viewer.PROVIDER, false);
    }

    @Transactional
    public RandevuCevabi iptalEt(Long id, RandevuIptalIstegi istek) {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        Randevu randevu = randevuBul(id);
        if (!randevu.getCustomer().getId().equals(musteri.getId())) {
            throw ApiHatasi.yetkiYok("Bu randevu size ait değil.");
        }
        durumGecisiKontrolu(randevu, RandevuDurumu.CANCELLED);
        LocalDateTime simdi = LocalDateTime.now(saat);
        if (!randevu.getScheduledAt().isAfter(simdi)) {
            throw ApiHatasi.cakisma("Saati geçmiş bir randevu iptal edilemez.");
        }
        odemeService.kaporayiIadeEt(randevu);
        randevu.setStatus(RandevuDurumu.CANCELLED);
        randevu.setCancelReason(GirdiDuzenleyici.metinDuzenle(istek == null ? null : istek.reason()));
        randevu.setCancelledAt(simdi);
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Viewer.CUSTOMER, false);
    }

    private void cakismaKontrolu(Usta usta, LocalDateTime at, Set<RandevuDurumu> durumlar, Long haricId) {
        int slot = ayarlar.booking().slotHours();
        if (randevuRepository.cakismaVarMi(usta.getId(), durumlar, at.minusHours(slot), at.plusHours(slot), haricId)) {
            throw ApiHatasi.cakisma("scheduledAt",
                    "Ustanın %s civarında başka bir randevusu var. Lütfen en az %d saat farklı bir zaman seçin."
                            .formatted(at.format(TIME), slot));
        }
    }

    private static void durumGecisiKontrolu(Randevu randevu, RandevuDurumu hedefDurum) {
        if (!randevu.getStatus().gecebilirMi(hedefDurum)) {
            throw ApiHatasi.cakisma("Randevu \"%s\" durumundayken \"%s\" yapılamaz."
                    .formatted(durumAdi(randevu.getStatus()), durumAdi(hedefDurum)));
        }
    }

    private Adres adresBulVeyaOlustur(Kullanici musteri, RandevuOlusturmaIstegi istek) {
        String il = istek.city().trim();
        String ilce = istek.district().trim();
        String line = istek.addressLine().trim();
        return adresRepository.findFirstByUserIdAndCityAndDistrictAndAddressLineAndActiveTrue(musteri.getId(), il, ilce, line)
                .orElseGet(() -> {
                    Adres adres = new Adres();
                    adres.setUser(musteri);
                    adres.setTitle("Randevu adresi");
                    adres.setCity(il);
                    adres.setDistrict(ilce);
                    adres.setAddressLine(line);
                    return adresRepository.save(adres);
                });
    }

    private Randevu randevuBul(Long id) {
        return randevuRepository.detayliGetir(id).orElseThrow(() -> ApiHatasi.bulunamadi("Randevu bulunamadı."));
    }

    private static Viewer goruntuleyenKim(Randevu randevu, Kullanici kullanici) {
        if (kullanici.getRole() == Rol.ADMIN) {
            return Viewer.ADMIN;
        }
        if (randevu.getCustomer().getId().equals(kullanici.getId())) {
            return Viewer.CUSTOMER;
        }
        if (randevu.getProvider().getUser().getId().equals(kullanici.getId())) {
            return Viewer.PROVIDER;
        }
        throw ApiHatasi.yetkiYok("Bu randevuyu görüntüleme yetkiniz yok.");
    }

    private SayfaCevabi<RandevuCevabi> sayfayaCevir(Page<Randevu> randevular, Viewer viewer) {
        Set<Long> reviewed = randevular.isEmpty() ? Set.of()
                : yorumRepository.yorumlananRandevular(randevular.map(Randevu::getId).getContent());
        return SayfaCevabi.of(randevular, randevu -> DtoMapper.randevuCevabi(randevu, viewer, reviewed.contains(randevu.getId())));
    }

    static String durumAdi(RandevuDurumu durum) {
        return switch (durum) {
            case PENDING -> "Onay bekliyor";
            case CONFIRMED -> "Onaylandı";
            case REJECTED -> "Reddedildi";
            case COMPLETED -> "Tamamlandı";
            case CANCELLED -> "İptal edildi";
        };
    }
}
