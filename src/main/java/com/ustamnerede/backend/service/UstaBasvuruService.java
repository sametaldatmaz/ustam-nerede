package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.UstaBasvuruIstegi;
import com.ustamnerede.backend.dto.response.AdminBasvuruCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.dto.response.UstaBasvuruCevabi;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.UstaBasvurusu;
import com.ustamnerede.backend.entity.UstaBelgesi;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.enums.BasvuruDurumu;
import com.ustamnerede.backend.entity.enums.BelgeTuru;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.KategoriRepository;
import com.ustamnerede.backend.repository.UstaBasvuruRepository;
import com.ustamnerede.backend.repository.UstaBelgeRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UstaBasvuruService {

    private static final int MAX_DOCUMENT_BYTES = 900 * 1024;

    private final UstaBasvuruRepository basvuruRepository;
    private final UstaBelgeRepository belgeRepository;
    private final UstaRepository ustaRepository;
    private final KategoriRepository kategoriRepository;
    private final AktifKullaniciService aktifKullaniciService;
    private final Clock saat;

    @Transactional(readOnly = true)
    public UstaBasvuruCevabi basvurum() {
        return cevabaCevir(aktifKullaniciService.ustaProfiliGetir());
    }

    @Transactional
    public UstaBasvuruCevabi basvuruGonder(UstaBasvuruIstegi istek) {
        Usta profil = duzenlenebilirProfil();
        if (!belgeRepository.existsByProviderIdAndType(profil.getId(), BelgeTuru.MASTERY_CERTIFICATE)) {
            throw ApiHatasi.gecersizIstek("Ustalık belgenizi yükleyin.");
        }
        List<Kategori> kategoriler = kategoriRepository.findAllById(istek.categoryIds());
        if (kategoriler.size() != istek.categoryIds().size() || kategoriler.stream().anyMatch(c -> !c.isActive())) {
            throw ApiHatasi.gecersizIstek("categoryIds", "Seçilen hizmetlerden biri bulunamadı veya artık kullanılmıyor.");
        }
        profil.setCategories(new HashSet<>(kategoriler));
        profil.setExperienceYears(istek.experienceYears());

        UstaBasvurusu basvuru = basvuruRepository.findById(profil.getId()).orElseGet(UstaBasvurusu::new);
        basvuru.setProvider(profil);
        basvuru.setBusinessName(istek.businessName().trim());
        basvuru.setBusinessAddress(istek.businessAddress().trim());
        basvuru.setTaxNumber(istek.taxNumber());
        basvuru.setReviewNote(null);
        basvuru.setSubmittedAt(LocalDateTime.now(saat));
        basvuruRepository.saveAndFlush(basvuru);
        return cevabaCevir(profil);
    }

    @Transactional
    public UstaBasvuruCevabi belgeYukle(BelgeTuru tur, byte[] veri) {
        Usta profil = duzenlenebilirProfil();
        if (veri.length > MAX_DOCUMENT_BYTES) {
            throw ApiHatasi.gecersizIstek("Belge en fazla 900 KB olabilir.");
        }
        UstaBelgesi belge = belgeRepository.findByProviderIdAndType(profil.getId(), tur)
                .orElseGet(UstaBelgesi::new);
        belge.setProviderId(profil.getId());
        belge.setType(tur);
        belge.setContentType(dosyaTurunuBul(veri));
        belge.setData(veri);
        belge.setUploadedAt(LocalDateTime.now(saat));
        belgeRepository.saveAndFlush(belge);
        return cevabaCevir(profil);
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<AdminBasvuruCevabi> bekleyenBasvurular(int sayfa, int boyut) {
        return SayfaCevabi.of(basvuruRepository.bekleyenleriGetir(Sayfalama.sayfaAyari(sayfa, boyut, Sort.by("submittedAt"))),
                basvuru -> adminCevabinaCevir(basvuru.getProvider()));
    }

    @Transactional(readOnly = true)
    public AdminBasvuruCevabi basvuruGetir(Long ustaId) {
        return adminCevabinaCevir(ustaRepository.findById(ustaId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı.")));
    }

    @Transactional(readOnly = true)
    public UstaBelgesi belgeGetir(Long ustaId, BelgeTuru tur) {
        return belgeRepository.findByProviderIdAndType(ustaId, tur)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Belge bulunamadı."));
    }

    @Transactional
    public AdminBasvuruCevabi basvuruReddet(Long ustaId, String neden) {
        UstaBasvurusu basvuru = basvuruRepository.findById(ustaId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Bu ustanın başvurusu yok."));
        basvuru.setReviewNote(neden.trim());
        basvuru.getProvider().setApproved(false);
        return adminCevabinaCevir(basvuru.getProvider());
    }

    private Usta duzenlenebilirProfil() {
        Usta profil = aktifKullaniciService.ustaProfiliGetir();
        if (profil.isApproved()) {
            throw ApiHatasi.cakisma("Hesabınız onaylı; başvuru bilgileri artık değiştirilemez.");
        }
        return profil;
    }

    private AdminBasvuruCevabi adminCevabinaCevir(Usta profil) {
        return new AdminBasvuruCevabi(DtoMapper.adminUstaCevabi(profil), cevabaCevir(profil));
    }

    private UstaBasvuruCevabi cevabaCevir(Usta profil) {
        UstaBasvurusu basvuru = basvuruRepository.findById(profil.getId()).orElse(null);
        var belgeler = belgeRepository.belgeOzetleri(profil.getId());
        if (basvuru == null) {
            return new UstaBasvuruCevabi(
                    profil.isApproved() ? BasvuruDurumu.APPROVED : BasvuruDurumu.NOT_SUBMITTED,
                    null, null, null, null, null, belgeler);
        }
        BasvuruDurumu durum = profil.isApproved() ? BasvuruDurumu.APPROVED
                : basvuru.getReviewNote() != null ? BasvuruDurumu.REJECTED : BasvuruDurumu.PENDING;
        return new UstaBasvuruCevabi(durum, basvuru.getBusinessName(), basvuru.getBusinessAddress(),
                basvuru.getTaxNumber(), basvuru.getReviewNote(), basvuru.getSubmittedAt(), belgeler);
    }

    private static String dosyaTurunuBul(byte[] veri) {
        String start = new String(veri, 0, Math.min(veri.length, 8), StandardCharsets.ISO_8859_1);
        if (start.startsWith("%PDF-")) {
            return "application/pdf";
        }
        if (start.startsWith("\u00FF\u00D8\u00FF")) {
            return "image/jpeg";
        }
        if (start.startsWith("\u0089PNG")) {
            return "image/png";
        }
        throw ApiHatasi.gecersizIstek("Belge PDF, JPG veya PNG olmalı.");
    }
}
