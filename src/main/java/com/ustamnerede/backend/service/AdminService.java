package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.response.AdminUstaCevabi;
import com.ustamnerede.backend.dto.response.AdminOzetCevabi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.KategoriRepository;
import com.ustamnerede.backend.repository.UstaBasvuruRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.YorumRepository;
import com.ustamnerede.backend.repository.DurumSayisi;
import com.ustamnerede.backend.repository.KullaniciRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Sort NEWEST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final KullaniciRepository kullaniciRepository;
    private final UstaRepository ustaRepository;
    private final UstaBasvuruRepository basvuruRepository;
    private final RandevuRepository randevuRepository;
    private final KategoriRepository kategoriRepository;
    private final YorumRepository yorumRepository;
    private final AktifKullaniciService aktifKullaniciService;

    @Transactional(readOnly = true)
    public AdminOzetCevabi ozet() {
        Map<RandevuDurumu, Long> byStatus = new EnumMap<>(RandevuDurumu.class);
        for (RandevuDurumu durum : RandevuDurumu.values()) {
            byStatus.put(durum, 0L);
        }
        for (DurumSayisi count : randevuRepository.durumaGoreSay()) {
            byStatus.put(count.status(), count.count());
        }
        return new AdminOzetCevabi(
                kullaniciRepository.count(),
                kullaniciRepository.countByRole(Rol.CUSTOMER),
                kullaniciRepository.countByRole(Rol.PROVIDER),
                ustaRepository.countByApprovedFalse(),
                randevuRepository.count(),
                byStatus,
                kategoriRepository.findAllByActiveTrueOrderByNameAsc().size(),
                yorumRepository.count());
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<KullaniciCevabi> kullanicilar(Rol role, int sayfa, int boyut) {
        var pageable = Sayfalama.sayfaAyari(sayfa, boyut, NEWEST);
        Page<Kullanici> kullanicilar = role == null ? kullaniciRepository.findAll(pageable) : kullaniciRepository.findAllByRole(role, pageable);
        return SayfaCevabi.of(kullanicilar, kullanici -> DtoMapper.kullaniciCevabi(kullanici, null));
    }

    @Transactional
    public KullaniciCevabi kullaniciAktiflikDegistir(Long kullaniciId, boolean aktif) {
        Kullanici kullanici = kullaniciRepository.findById(kullaniciId).orElseThrow(() -> ApiHatasi.bulunamadi("Kullanıcı bulunamadı."));
        if (kullanici.getId().equals(aktifKullaniciService.aktifKullaniciId())) {
            throw ApiHatasi.gecersizIstek("Kendi hesabınızı devre dışı bırakamazsınız.");
        }
        if (kullanici.getRole() == Rol.ADMIN) {
            throw ApiHatasi.gecersizIstek("Yönetici hesapları bu ekrandan devre dışı bırakılamaz.");
        }
        kullanici.setEnabled(aktif);
        return DtoMapper.kullaniciCevabi(kullanici, null);
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<AdminUstaCevabi> ustalar(Boolean onayli, int sayfa, int boyut) {
        return SayfaCevabi.of(ustaRepository.adminIcinListele(onayli, Sayfalama.sayfaAyari(sayfa, boyut, NEWEST)),
                DtoMapper::adminUstaCevabi);
    }

    @Transactional
    public AdminUstaCevabi ustaOnayla(Long ustaId, boolean onayli) {
        Usta usta = ustaRepository.findById(ustaId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı."));
        usta.setApproved(onayli);
        if (onayli) {
            basvuruRepository.findById(ustaId).ifPresent(basvuru -> basvuru.setReviewNote(null));
        }
        return DtoMapper.adminUstaCevabi(usta);
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<RandevuCevabi> randevular(RandevuDurumu durum, int sayfa, int boyut) {
        Page<com.ustamnerede.backend.entity.Randevu> randevular =
                randevuRepository.adminIcinListele(durum, Sayfalama.sayfaAyari(sayfa, boyut, NEWEST));
        Set<Long> reviewed = randevular.isEmpty() ? Set.of()
                : yorumRepository.yorumlananRandevular(randevular.map(b -> b.getId()).getContent());
        return SayfaCevabi.of(randevular,
                randevu -> DtoMapper.randevuCevabi(randevu, DtoMapper.Viewer.ADMIN, reviewed.contains(randevu.getId())));
    }
}
