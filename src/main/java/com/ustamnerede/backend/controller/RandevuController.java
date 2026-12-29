package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.RandevuIptalIstegi;
import com.ustamnerede.backend.dto.request.RandevuOlusturmaIstegi;
import com.ustamnerede.backend.dto.request.RandevuDurumIstegi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.ListeCevabi;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.service.RandevuService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class RandevuController {

    private final RandevuService randevuService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public RandevuCevabi randevuOlustur(@Valid @RequestBody RandevuOlusturmaIstegi istek) {
        return randevuService.randevuOlustur(istek);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ListeCevabi<RandevuCevabi> randevularim() {
        return randevuService.randevularim();
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ListeCevabi<RandevuCevabi> ustaRandevulari(@RequestParam(required = false) RandevuDurumu status) {
        return randevuService.ustaRandevulari(status);
    }

    @GetMapping("/{id}")
    public RandevuCevabi randevuGetir(@PathVariable Long id) {
        return randevuService.randevuGetir(id);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('PROVIDER')")
    public RandevuCevabi durumGuncelle(@PathVariable Long id, @Valid @RequestBody RandevuDurumIstegi istek) {
        return randevuService.durumGuncelle(id, istek);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RandevuCevabi iptalEt(@PathVariable Long id, @Valid @RequestBody(required = false) RandevuIptalIstegi istek) {
        return randevuService.iptalEt(id, istek);
    }
}
