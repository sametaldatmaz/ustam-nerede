package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.UstaBasvuruIstegi;
import com.ustamnerede.backend.dto.request.UstaProfilIstegi;
import com.ustamnerede.backend.dto.response.UstaProfilCevabi;
import com.ustamnerede.backend.dto.response.ListeCevabi;
import com.ustamnerede.backend.dto.response.UstaBasvuruCevabi;
import com.ustamnerede.backend.dto.response.UstaCevabi;
import com.ustamnerede.backend.dto.response.YorumCevabi;
import com.ustamnerede.backend.entity.enums.BelgeTuru;
import com.ustamnerede.backend.service.UstaBasvuruService;
import com.ustamnerede.backend.service.UstaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class UstaController {

    private final UstaService ustaService;
    private final UstaBasvuruService basvuruService;

    @GetMapping
    public ListeCevabi<UstaCevabi> ustaAra(@RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String city) {
        return ustaService.ustaAra(categoryId, city);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaProfilCevabi ustaProfilim() {
        return ustaService.ustaProfilim();
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaProfilCevabi ustaProfilimiKaydet(@Valid @RequestBody UstaProfilIstegi istek) {
        return ustaService.ustaProfilimiKaydet(istek);
    }

    @PutMapping("/me/photo")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaProfilCevabi fotografYukle(@RequestBody byte[] veri) {
        return ustaService.fotografYukle(veri);
    }

    @DeleteMapping("/me/photo")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaProfilCevabi fotografiKaldir() {
        return ustaService.fotografiKaldir();
    }

    @GetMapping("/me/application")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaBasvuruCevabi basvurum() {
        return basvuruService.basvurum();
    }

    @PutMapping("/me/application")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaBasvuruCevabi basvuruyuGonder(@Valid @RequestBody UstaBasvuruIstegi istek) {
        return basvuruService.basvuruyuGonder(istek);
    }

    @PutMapping("/me/documents/{type}")
    @PreAuthorize("hasRole('PROVIDER')")
    public UstaBasvuruCevabi belgeYukle(@PathVariable BelgeTuru type, @RequestBody byte[] veri) {
        return basvuruService.belgeYukle(type, veri);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> fotografGetir(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
                .body(ustaService.fotografGetir(id));
    }

    @GetMapping("/{id}")
    public UstaCevabi ustaIncele(@PathVariable Long id) {
        return ustaService.ustaIncele(id);
    }

    @GetMapping("/{id}/reviews")
    public ListeCevabi<YorumCevabi> yorumlar(@PathVariable Long id) {
        return ustaService.yorumlar(id);
    }
}
