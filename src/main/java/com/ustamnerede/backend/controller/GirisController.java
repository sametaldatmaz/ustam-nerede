package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.HesapSilmeIstegi;
import com.ustamnerede.backend.dto.request.HesapGuncellemeIstegi;
import com.ustamnerede.backend.dto.request.GirisIstegi;
import com.ustamnerede.backend.dto.request.KayitIstegi;
import com.ustamnerede.backend.dto.response.GirisCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.service.HesapService;
import com.ustamnerede.backend.service.GirisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class GirisController {

    private final GirisService girisService;
    private final HesapService hesapService;

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public GirisCevabi uyeOl(@Valid @RequestBody KayitIstegi istek) {
        return girisService.uyeOl(istek);
    }

    @PostMapping("/api/auth/login")
    public GirisCevabi girisYap(@Valid @RequestBody GirisIstegi istek) {
        return girisService.girisYap(istek);
    }

    @GetMapping("/api/users/me")
    public KullaniciCevabi profilim() {
        return girisService.profilim();
    }

    @PutMapping("/api/users/me")
    public KullaniciCevabi profilimiKaydet(@Valid @RequestBody HesapGuncellemeIstegi istek) {
        return girisService.profilimiKaydet(istek);
    }

    @DeleteMapping("/api/users/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hesabimiSil(@Valid @RequestBody HesapSilmeIstegi istek) {
        hesapService.hesabimiSil(istek);
    }
}
