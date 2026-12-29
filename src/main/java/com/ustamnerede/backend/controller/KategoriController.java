package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.KategoriIstegi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.service.KategoriService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    public List<KategoriCevabi> hizmetler() {
        return kategoriService.hizmetler();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public KategoriCevabi kategoriEkle(@Valid @RequestBody KategoriIstegi istek) {
        return kategoriService.kategoriEkle(istek);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public KategoriCevabi kategoriyiGizleYayinla(@PathVariable Long id, @Valid @RequestBody KategoriIstegi istek) {
        return kategoriService.kategoriyiGizleYayinla(id, istek);
    }
}
