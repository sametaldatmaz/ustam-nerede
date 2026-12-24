package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.UstaProfilIstegi;
import com.ustamnerede.backend.dto.response.UstaProfilCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.dto.response.UstaCevabi;
import com.ustamnerede.backend.dto.response.YorumCevabi;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.UstaFotografi;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.KategoriRepository;
import com.ustamnerede.backend.repository.UstaFotografRepository;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.YorumRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UstaService {

    private static final Sort LISTING_SORT = Sort.by(Sort.Order.desc("averageRating"), Sort.Order.desc("reviewCount"),
            Sort.Order.asc("id"));
    private static final int MAX_PHOTO_BYTES = 500 * 1024;

    private final UstaRepository ustaRepository;
    private final UstaFotografRepository fotografRepository;
    private final KategoriRepository kategoriRepository;
    private final YorumRepository yorumRepository;
    private final AktifKullaniciService aktifKullaniciService;

    @Transactional(readOnly = true)
    public SayfaCevabi<UstaCevabi> ustaAra(Long kategoriId, String il, int sayfa, int boyut) {
        return SayfaCevabi.of(
                ustaRepository.ustaAra(kategoriId, GirdiDuzenleyici.metinDuzenle(il), Sayfalama.sayfaAyari(sayfa, boyut, LISTING_SORT)),
                DtoMapper::ustaCevabi);
    }

    @Transactional(readOnly = true)
    public UstaCevabi ustaGetir(Long id) {
        return DtoMapper.ustaCevabi(listedekiUstayiBul(id));
    }

    @Transactional(readOnly = true)
    public SayfaCevabi<YorumCevabi> yorumlar(Long ustaId, int sayfa, int boyut) {
        listedekiUstayiBul(ustaId);
        return SayfaCevabi.of(
                yorumRepository.findAllByProviderId(ustaId, Sayfalama.sayfaAyari(sayfa, boyut, Sort.by(Sort.Direction.DESC, "createdAt"))),
                DtoMapper::yorumCevabi);
    }

    @Transactional(readOnly = true)
    public UstaProfilCevabi profilim() {
        Usta profil = aktifKullaniciService.ustaProfiliGetir();
        return new UstaProfilCevabi(DtoMapper.ustaCevabi(profil), profil.isApproved());
    }

    @Transactional
    public UstaProfilCevabi profilimiGuncelle(UstaProfilIstegi istek) {
        Usta profil = aktifKullaniciService.ustaProfiliGetir();

        List<Kategori> kategoriler = kategoriRepository.findAllById(istek.categoryIds());
        if (kategoriler.size() != istek.categoryIds().size() || kategoriler.stream().anyMatch(c -> !c.isActive())) {
            throw ApiHatasi.gecersizIstek("categoryIds", "Seçilen kategorilerden biri bulunamadı veya artık kullanılmıyor.");
        }

        profil.setHeadline(GirdiDuzenleyici.metinDuzenle(istek.headline()));
        String photoUrl = GirdiDuzenleyici.metinDuzenle(istek.photoUrl());
        if (!Objects.equals(photoUrl, profil.getPhotoUrl())) {
            profil.setPhotoUrl(fotografAdresiKontrolu(photoUrl));
            fotografRepository.deleteById(profil.getId());
        }
        profil.setBio(GirdiDuzenleyici.metinDuzenle(istek.bio()));
        profil.setExperienceYears(istek.experienceYears());
        profil.setCity(istek.city().trim());
        profil.setDistrict(GirdiDuzenleyici.metinDuzenle(istek.district()));
        profil.setAvailable(istek.available());
        profil.setCategories(new HashSet<>(kategoriler));
        return new UstaProfilCevabi(DtoMapper.ustaCevabi(profil), profil.isApproved());
    }

    @Transactional
    public UstaProfilCevabi fotografYukle(byte[] veri) {
        if (veri.length > MAX_PHOTO_BYTES) {
            throw ApiHatasi.gecersizIstek("Fotoğraf en fazla 500 KB olabilir.");
        }
        if (veri.length < 3 || veri[0] != (byte) 0xFF || veri[1] != (byte) 0xD8 || veri[2] != (byte) 0xFF) {
            throw ApiHatasi.gecersizIstek("Fotoğraf JPEG biçiminde olmalı.");
        }
        Usta profil = aktifKullaniciService.ustaProfiliGetir();
        fotografRepository.save(new UstaFotografi(profil.getId(), veri));
        profil.setPhotoUrl("/api/providers/" + profil.getId() + "/photo?v=" + System.currentTimeMillis());
        return new UstaProfilCevabi(DtoMapper.ustaCevabi(profil), profil.isApproved());
    }

    @Transactional
    public UstaProfilCevabi fotografSil() {
        Usta profil = aktifKullaniciService.ustaProfiliGetir();
        fotografRepository.deleteById(profil.getId());
        profil.setPhotoUrl(null);
        return new UstaProfilCevabi(DtoMapper.ustaCevabi(profil), profil.isApproved());
    }

    @Transactional(readOnly = true)
    public byte[] fotografGetir(Long ustaId) {
        return fotografRepository.findById(ustaId)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Fotoğraf bulunamadı."))
                .getData();
    }

    private Usta listedekiUstayiBul(Long id) {
        return ustaRepository.onayliUstaGetir(id).orElseThrow(() -> ApiHatasi.bulunamadi("Usta bulunamadı."));
    }

    private static String fotografAdresiKontrolu(String url) {
        if (url == null) {
            return null;
        }
        try {
            URI uri = URI.create(url);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null) {
                return url;
            }
        } catch (IllegalArgumentException ignored) {
        }
        throw ApiHatasi.gecersizIstek("photoUrl", "Fotoğraf adresi https:// ile başlayan geçerli bir bağlantı olmalı.");
    }
}
