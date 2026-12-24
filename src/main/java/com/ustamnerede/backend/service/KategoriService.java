package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.KategoriIstegi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.KategoriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KategoriService {

    private final KategoriRepository kategoriRepository;

    @Transactional(readOnly = true)
    public List<KategoriCevabi> aktifKategoriler() {
        return kategoriRepository.findAllByActiveTrueOrderByNameAsc().stream().map(DtoMapper::kategoriCevabi).toList();
    }

    @Transactional(readOnly = true)
    public KategoriCevabi aktifKategoriGetir(Long id) {
        return kategoriRepository.findByIdAndActiveTrue(id).map(DtoMapper::kategoriCevabi)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Kategori bulunamadı."));
    }

    @Transactional(readOnly = true)
    public List<KategoriCevabi> tumKategoriler() {
        return kategoriRepository.findAll(Sort.by("name")).stream().map(DtoMapper::kategoriCevabi).toList();
    }

    @Transactional
    public KategoriCevabi kategoriEkle(KategoriIstegi istek) {
        String name = istek.name().trim();
        if (kategoriRepository.existsByName(name)) {
            throw ApiHatasi.cakisma("name", "Bu isimde bir kategori zaten var.");
        }
        Kategori kategori = new Kategori();
        bilgileriDoldur(kategori, istek, name);
        return DtoMapper.kategoriCevabi(kategoriRepository.saveAndFlush(kategori));
    }

    @Transactional
    public KategoriCevabi kategoriGuncelle(Long id, KategoriIstegi istek) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Kategori bulunamadı."));
        String name = istek.name().trim();
        if (kategoriRepository.existsByNameAndIdNot(name, id)) {
            throw ApiHatasi.cakisma("name", "Bu isimde bir kategori zaten var.");
        }
        bilgileriDoldur(kategori, istek, name);
        return DtoMapper.kategoriCevabi(kategori);
    }

    @Transactional
    public void kategoriSil(Long id) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> ApiHatasi.bulunamadi("Kategori bulunamadı."));
        kategori.setActive(false);
    }

    private static void bilgileriDoldur(Kategori kategori, KategoriIstegi istek, String name) {
        kategori.setName(name);
        kategori.setDescription(GirdiDuzenleyici.metinDuzenle(istek.description()));
        kategori.setIconUrl(GirdiDuzenleyici.metinDuzenle(istek.iconUrl()));
        if (istek.active() != null) {
            kategori.setActive(istek.active());
        }
    }
}
