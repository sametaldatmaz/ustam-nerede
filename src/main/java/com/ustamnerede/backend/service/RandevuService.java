package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.RandevuIptalIstegi;
import com.ustamnerede.backend.dto.request.RandevuOlusturmaIstegi;
import com.ustamnerede.backend.dto.request.UcretKalemiIstegi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.ListeCevabi;
import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.mapper.DtoMapper.Goruntuleyen;
import com.ustamnerede.backend.repository.AdresRepository;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.YorumRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RandevuService {

    private static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr"));

    private final RandevuRepository randevuRepository;
    private final UstaRepository ustaRepository;
    private final AdresRepository adresRepository;
    private final YorumRepository yorumRepository;
    private final AktifKullaniciService aktifKullaniciService;
    private final AppProperties ayarlar;
    private final OdemeService odemeService;
    private final Clock saat;

    @Transactional
    public RandevuCevabi randevuAl(RandevuOlusturmaIstegi istek) {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        LocalDateTime randevuZamani = istek.scheduledAt();

        tarihKontrolu(randevuZamani);
        Usta usta = ustaBul(istek.providerId(), musteri);
        Kategori kategori = kategoriBul(usta, istek.categoryId());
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
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.CUSTOMER, false);
    }

    @Transactional(readOnly = true)
    public ListeCevabi<RandevuCevabi> randevularim() {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        return listeyeCevir(randevuRepository.randevularim(musteri.getId()), Goruntuleyen.CUSTOMER);
    }

    @Transactional(readOnly = true)
    public ListeCevabi<RandevuCevabi> ustaPaneli(RandevuDurumu durum) {
        Usta usta = aktifKullaniciService.ustaProfiliGetir();
        return listeyeCevir(randevuRepository.ustaPaneli(usta.getId(), durum), Goruntuleyen.PROVIDER);
    }

    @Transactional(readOnly = true)
    public RandevuCevabi randevuGetir(Long id) {
        Kullanici kullanici = aktifKullaniciService.kullaniciGetir();
        Randevu randevu = randevuBul(id);
        Goruntuleyen goruntuleyen = goruntuleyenKim(randevu, kullanici);
        return DtoMapper.randevuCevabi(randevu, goruntuleyen, yorumRepository.existsByBookingId(randevu.getId()));
    }

    @Transactional
    public RandevuCevabi randevuyuOnayla(Long id) {
        Randevu randevu = ustaninRandevusu(id);
        durumGecisiKontrolu(randevu, RandevuDurumu.CONFIRMED);
        if (!randevu.getScheduledAt().isAfter(LocalDateTime.now(saat))) {
            throw ApiHatasi.cakisma("Saati geçmiş bir randevu onaylanamaz.");
        }
        odemeService.kaporaKontrolu(randevu);
        Usta usta = randevu.getProvider();
        ustaRepository.kilitleyerekGetir(usta.getId());
        cakismaKontrolu(usta, randevu.getScheduledAt(), EnumSet.of(RandevuDurumu.CONFIRMED), randevu.getId());
        randevu.setStatus(RandevuDurumu.CONFIRMED);
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.PROVIDER, false);
    }

    @Transactional
    public RandevuCevabi randevuyuReddet(Long id, String neden) {
        Randevu randevu = ustaninRandevusu(id);
        durumGecisiKontrolu(randevu, RandevuDurumu.REJECTED);
        odemeService.kaporayiIadeEt(randevu);
        randevu.setCancelReason(GirdiDuzenleyici.metinDuzenle(neden));
        randevu.setStatus(RandevuDurumu.REJECTED);
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.PROVIDER, false);
    }

    @Transactional
    public RandevuCevabi isiTamamla(Long id, List<UcretKalemiIstegi> kalemler) {
        Randevu randevu = ustaninRandevusu(id);
        durumGecisiKontrolu(randevu, RandevuDurumu.COMPLETED);
        odemeService.ucretGir(randevu, kalemler);
        randevu.setCompletedAt(LocalDateTime.now(saat));
        randevu.setStatus(RandevuDurumu.COMPLETED);
        randevuRepository.flush();
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.PROVIDER, false);
    }

    @Transactional
    public RandevuCevabi randevuyuIptalEt(Long id, RandevuIptalIstegi istek) {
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
        return DtoMapper.randevuCevabi(randevu, Goruntuleyen.CUSTOMER, false);
    }

    private Randevu ustaninRandevusu(Long id) {
        Usta ben = aktifKullaniciService.ustaProfiliGetir();
        Randevu randevu = randevuBul(id);
        if (!randevu.getProvider().getId().equals(ben.getId())) {
            throw ApiHatasi.yetkiYok("Bu randevu size ait değil.");
        }
        return randevu;
    }

    private void tarihKontrolu(LocalDateTime randevuZamani) {
        LocalDateTime simdi = LocalDateTime.now(saat);
        int enFazlaGun = ayarlar.booking().maxDaysAhead();
        if (!randevuZamani.isAfter(simdi)) {
            throw ApiHatasi.gecersizIstek("scheduledAt", "Geçmiş bir tarih veya saat için randevu oluşturulamaz.");
        }
        if (randevuZamani.isAfter(simdi.plusDays(enFazlaGun))) {
            throw ApiHatasi.gecersizIstek("scheduledAt",
                    "En fazla %d gün sonrası için randevu alınabilir.".formatted(enFazlaGun));
        }
    }

    private Usta ustaBul(Long ustaId, Kullanici musteri) {
        Usta usta = ustaRepository.kilitleyerekGetir(ustaId)
                .filter(u -> u.isApproved() && u.getUser().isEnabled())
                .orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı."));
        if (usta.getUser().getId().equals(musteri.getId())) {
            throw ApiHatasi.gecersizIstek("Kendinize randevu oluşturamazsınız.");
        }
        if (!usta.isAvailable()) {
            throw ApiHatasi.cakisma("Bu usta şu anda yeni randevu kabul etmiyor.");
        }
        return usta;
    }

    private static Kategori kategoriBul(Usta usta, Long kategoriId) {
        return usta.getCategories().stream()
                .filter(k -> k.getId().equals(kategoriId) && k.isActive())
                .findFirst()
                .orElseThrow(() -> ApiHatasi.gecersizIstek("categoryId", "Seçilen hizmet bu ustanın kategorileri arasında değil."));
    }

    private void cakismaKontrolu(Usta usta, LocalDateTime at, Set<RandevuDurumu> durumlar, Long haricId) {
        int slot = ayarlar.booking().slotHours();
        if (randevuRepository.cakismaVarMi(usta.getId(), durumlar, at.minusHours(slot), at.plusHours(slot), haricId)) {
            throw ApiHatasi.cakisma("scheduledAt",
                    "Ustanın %s civarında başka bir randevusu var. Lütfen en az %d saat farklı bir zaman seçin."
                            .formatted(at.format(TARIH_BICIMI), slot));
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
        return randevuRepository.randevuGetir(id).orElseThrow(() -> ApiHatasi.bulunamadi("Randevu bulunamadı."));
    }

    private static Goruntuleyen goruntuleyenKim(Randevu randevu, Kullanici kullanici) {
        if (kullanici.getRole() == Rol.ADMIN) {
            return Goruntuleyen.ADMIN;
        }
        if (randevu.getCustomer().getId().equals(kullanici.getId())) {
            return Goruntuleyen.CUSTOMER;
        }
        if (randevu.getProvider().getUser().getId().equals(kullanici.getId())) {
            return Goruntuleyen.PROVIDER;
        }
        throw ApiHatasi.yetkiYok("Bu randevuyu görüntüleme yetkiniz yok.");
    }

    private ListeCevabi<RandevuCevabi> listeyeCevir(List<Randevu> randevular, Goruntuleyen goruntuleyen) {
        Set<Long> reviewed = randevular.isEmpty() ? Set.of()
                : yorumRepository.yorumlananRandevular(randevular.stream().map(Randevu::getId).toList());
        return ListeCevabi.of(randevular, randevu -> DtoMapper.randevuCevabi(randevu, goruntuleyen, reviewed.contains(randevu.getId())));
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
