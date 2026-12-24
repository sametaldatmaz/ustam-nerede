package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.HesapSilmeIstegi;
import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.repository.AdresRepository;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.UstaBasvuruRepository;
import com.ustamnerede.backend.repository.UstaBelgeRepository;
import com.ustamnerede.backend.repository.UstaFotografRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HesapService {

    static final String DELETED_FIRST_NAME = "Silinmiş";
    static final String DELETED_LAST_NAME = "Kullanıcı";
    private static final String DELETED_TEXT = "Hesap silindi";
    private static final String CANCEL_REASON = "Hesap sahibi hesabını sildi.";

    private final AktifKullaniciService aktifKullaniciService;
    private final RandevuRepository randevuRepository;
    private final AdresRepository adresRepository;
    private final UstaRepository ustaRepository;
    private final UstaFotografRepository fotografRepository;
    private final UstaBelgeRepository belgeRepository;
    private final UstaBasvuruRepository basvuruRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock saat;

    @Transactional
    public void hesabimiSil(HesapSilmeIstegi istek) {
        Kullanici kullanici = aktifKullaniciService.kullaniciGetir();
        if (kullanici.getRole() == Rol.ADMIN) {
            throw ApiHatasi.yetkiYok("Yönetici hesabı uygulama üzerinden silinemez.");
        }
        if (!passwordEncoder.matches(istek.password(), kullanici.getPasswordHash())) {
            throw ApiHatasi.gecersizIstek("password", "Şifre hatalı.");
        }
        LocalDateTime simdi = LocalDateTime.now(saat);

        for (Adres adres : adresRepository.findAllByUserId(kullanici.getId())) {
            adres.setTitle(DELETED_TEXT);
            adres.setAddressLine(DELETED_TEXT);
            adres.setDefaultAddress(false);
            adres.setActive(false);
        }
        for (Randevu randevu : randevuRepository.findAllByCustomerId(kullanici.getId())) {
            if (RandevuDurumu.ACTIVE.contains(randevu.getStatus())) {
                randevu.setStatus(RandevuDurumu.CANCELLED);
                randevu.setCancelReason(CANCEL_REASON);
                randevu.setCancelledAt(simdi);
            }
            randevu.adresiKopyala(randevu.getAddress());
        }

        ustaRepository.findByUserId(kullanici.getId()).ifPresent(profil -> {
            for (Randevu randevu : randevuRepository.findAllByProviderIdAndStatusIn(profil.getId(), RandevuDurumu.ACTIVE)) {
                randevu.setStatus(randevu.getStatus() == RandevuDurumu.PENDING ? RandevuDurumu.REJECTED : RandevuDurumu.CANCELLED);
                randevu.setCancelReason(CANCEL_REASON);
                randevu.setCancelledAt(simdi);
            }
            profil.setApproved(false);
            profil.setAvailable(false);
            profil.setHeadline(null);
            profil.setPhotoUrl(null);
            fotografRepository.deleteById(profil.getId());
            belgeRepository.deleteAllByProviderId(profil.getId());
            basvuruRepository.deleteById(profil.getId());
            profil.setBio(null);
            profil.setDistrict(null);
        });

        kullanici.setFirstName(DELETED_FIRST_NAME);
        kullanici.setLastName(DELETED_LAST_NAME);
        kullanici.setEmail("silindi-" + kullanici.getId() + "-" + UUID.randomUUID() + "@silindi.invalid");
        kullanici.setPhone(null);
        kullanici.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        kullanici.setEnabled(false);
        randevuRepository.flush();
    }
}
