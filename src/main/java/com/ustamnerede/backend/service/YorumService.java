package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.YorumIstegi;
import com.ustamnerede.backend.dto.response.YorumCevabi;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Yorum;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.RandevuRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.PuanOzeti;
import com.ustamnerede.backend.repository.YorumRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class YorumService {

    private final YorumRepository yorumRepository;
    private final RandevuRepository randevuRepository;
    private final UstaRepository ustaRepository;
    private final AktifKullaniciService aktifKullaniciService;
    private final IcerikDenetleyici icerikDenetleyici;

    @Transactional
    public YorumCevabi yorumuGonder(YorumIstegi istek) {
        Kullanici musteri = aktifKullaniciService.kullaniciGetir();
        Randevu randevu = randevuRepository.randevuGetir(istek.bookingId())
                .orElseThrow(() -> ApiHatasi.bulunamadi("Randevu bulunamadı."));
        if (!randevu.getCustomer().getId().equals(musteri.getId())) {
            throw ApiHatasi.yetkiYok("Yalnızca kendi randevunuzu değerlendirebilirsiniz.");
        }
        if (randevu.getStatus() != RandevuDurumu.COMPLETED) {
            throw ApiHatasi.cakisma("Yalnızca tamamlanan randevular değerlendirilebilir.");
        }
        if (yorumRepository.existsByBookingId(randevu.getId())) {
            throw ApiHatasi.cakisma("Bu randevuyu zaten değerlendirdiniz.");
        }
        String yorumMetni = GirdiDuzenleyici.metinDuzenle(istek.comment());
        icerikDenetleyici.kontrolEt(yorumMetni);

        Usta usta = ustaRepository.kilitleyerekGetir(randevu.getProvider().getId())
                .orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı."));

        Yorum yorum = new Yorum();
        yorum.setBooking(randevu);
        yorum.setCustomer(musteri);
        yorum.setProvider(usta);
        yorum.setRating(istek.rating());
        yorum.setComment(yorumMetni);
        try {
            yorumRepository.saveAndFlush(yorum);
        } catch (DataIntegrityViolationException ex) {
            throw ApiHatasi.cakisma("Bu randevuyu zaten değerlendirdiniz.");
        }

        PuanOzeti ozet = yorumRepository.puanOzetiHesapla(usta.getId());
        usta.setAverageRating(BigDecimal.valueOf(ozet.average()).setScale(2, RoundingMode.HALF_UP));
        usta.setReviewCount(ozet.count().intValue());
        return DtoMapper.yorumCevabi(yorum);
    }
}
