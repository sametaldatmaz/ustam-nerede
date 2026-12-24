package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.OdemeItirazIstegi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.OdemeBaslatmaCevabi;
import com.ustamnerede.backend.dto.response.OdemeAyarCevabi;
import com.ustamnerede.backend.service.OdemeService;
import com.ustamnerede.backend.service.OdemeService.ClientContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class OdemeController {

    private final OdemeService odemeService;
    private final AppProperties ayarlar;

    @GetMapping("/config")
    public OdemeAyarCevabi ayarlar() {
        return odemeService.ayarlar();
    }

    @PostMapping("/bookings/{id}/deposit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OdemeBaslatmaCevabi kaporaOde(@PathVariable Long id, HttpServletRequest istek) {
        return odemeService.kaporaBaslat(id, istemciBilgisi(istek));
    }

    @PostMapping("/bookings/{id}/remaining")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OdemeBaslatmaCevabi kalaniOde(@PathVariable Long id, HttpServletRequest istek) {
        return odemeService.kalanOdemeBaslat(id, istemciBilgisi(istek));
    }

    @PostMapping("/bookings/{id}/approve")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RandevuCevabi ucretiOnayla(@PathVariable Long id) {
        return odemeService.ucretiOnayla(id);
    }

    @PostMapping("/bookings/{id}/dispute")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RandevuCevabi itirazEt(@PathVariable Long id, @Valid @RequestBody OdemeItirazIstegi istek) {
        return odemeService.itirazEt(id, istek.reason());
    }

    @PostMapping("/callback/{conversationId}")
    public ResponseEntity<Void> odemeDonusu(@PathVariable String conversationId,
                                         @RequestParam(required = false) String token) {
        String yonlendirmeAdresi = odemeService.odemeSonucunuIsle(conversationId, token);
        return ResponseEntity.status(HttpStatus.SEE_OTHER).header(HttpHeaders.LOCATION, yonlendirmeAdresi).build();
    }

    private ClientContext istemciBilgisi(HttpServletRequest istek) {
        String configured = ayarlar.payment().publicUrl();
        String origin = istek.getHeader(HttpHeaders.ORIGIN);
        String baseUrl;
        if (configured != null && !configured.isBlank()) {
            baseUrl = configured;
        } else if (origin != null && origin.matches("https?://[A-Za-z0-9.:-]+")) {
            baseUrl = origin;
        } else {
            baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        }
        return new ClientContext(istemciIp(istek), baseUrl);
    }

    private static String istemciIp(HttpServletRequest istek) {
        String forwarded = istek.getHeader("X-Forwarded-For");
        String ip = forwarded != null && !forwarded.isBlank() ? forwarded.split(",")[0].trim() : istek.getRemoteAddr();
        return ip.length() > 45 ? ip.substring(0, 45) : ip;
    }
}
