package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.KategoriIstegi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.service.KategoriService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class KategoriController {

    private final KategoriService kategoriService;

    @GetMapping
    public List<KategoriCevabi> listele() {
        return kategoriService.aktifKategoriler();
    }

    @GetMapping("/{id}")
    public KategoriCevabi kategoriGetir(@PathVariable Long id) {
        return kategoriService.aktifKategoriGetir(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public KategoriCevabi kategoriEkle(@Valid @RequestBody KategoriIstegi istek) {
        return kategoriService.kategoriEkle(istek);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public KategoriCevabi kategoriGuncelle(@PathVariable Long id, @Valid @RequestBody KategoriIstegi istek) {
        return kategoriService.kategoriGuncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void kategoriSil(@PathVariable Long id) {
        kategoriService.kategoriSil(id);
    }
}
