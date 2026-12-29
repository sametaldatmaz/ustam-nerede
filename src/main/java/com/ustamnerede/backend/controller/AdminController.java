package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.AdminOnayIstegi;
import com.ustamnerede.backend.dto.request.AdminOdemeCozumIstegi;
import com.ustamnerede.backend.dto.request.BasvuruRetIstegi;
import com.ustamnerede.backend.dto.response.AdminBasvuruCevabi;
import com.ustamnerede.backend.dto.response.AdminUstaCevabi;
import com.ustamnerede.backend.dto.response.AdminOzetCevabi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.dto.response.ListeCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.entity.UstaBelgesi;
import com.ustamnerede.backend.entity.enums.BelgeTuru;
import com.ustamnerede.backend.service.AdminService;
import com.ustamnerede.backend.service.KategoriService;
import com.ustamnerede.backend.service.OdemeService;
import com.ustamnerede.backend.service.UstaBasvuruService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UstaBasvuruService basvuruService;
    private final KategoriService kategoriService;
    private final OdemeService odemeService;

    @GetMapping("/stats")
    public AdminOzetCevabi adminPaneli() {
        return adminService.adminPaneli();
    }

    @GetMapping("/users")
    public ListeCevabi<KullaniciCevabi> kullanicilar() {
        return adminService.kullanicilar();
    }

    @PutMapping("/users/{id}/enabled")
    public KullaniciCevabi hesabiAcKapat(@PathVariable Long id, @Valid @RequestBody AdminOnayIstegi istek) {
        return adminService.hesabiAcKapat(id, istek.value());
    }

    @GetMapping("/providers")
    public ListeCevabi<AdminUstaCevabi> ustalar() {
        return adminService.ustalar();
    }

    @PutMapping("/providers/{id}/approval")
    public AdminUstaCevabi ustayiOnayla(@PathVariable Long id, @Valid @RequestBody AdminOnayIstegi istek) {
        return adminService.ustayiOnayla(id, istek.value());
    }

    @GetMapping("/applications")
    public ListeCevabi<AdminBasvuruCevabi> yeniUstaBasvurulari() {
        return basvuruService.yeniUstaBasvurulari();
    }

    @GetMapping("/providers/{id}/application")
    public AdminBasvuruCevabi bilgiVeBelgeler(@PathVariable Long id) {
        return basvuruService.bilgiVeBelgeler(id);
    }

    @PutMapping("/providers/{id}/rejection")
    public AdminBasvuruCevabi basvuruyuReddet(@PathVariable Long id,
                                                      @Valid @RequestBody BasvuruRetIstegi istek) {
        return basvuruService.basvuruyuReddet(id, istek.reason());
    }

    @GetMapping("/providers/{id}/documents/{type}")
    public ResponseEntity<byte[]> belgeyiAc(@PathVariable Long id, @PathVariable BelgeTuru type) {
        UstaBelgesi belge = basvuruService.belgeyiAc(id, type);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(belge.getContentType()))
                .body(belge.getData());
    }

    @GetMapping("/bookings")
    public ListeCevabi<RandevuCevabi> randevular() {
        return adminService.randevular();
    }

    @GetMapping("/payments/issues")
    public ListeCevabi<RandevuCevabi> odemeSorunlari() {
        return odemeService.odemeSorunlari();
    }

    @PostMapping("/payments/bookings/{id}/resolve")
    public RandevuCevabi ucretiOnaylaVeTahsilEt(@PathVariable Long id, @Valid @RequestBody AdminOdemeCozumIstegi istek) {
        return odemeService.ucretiOnaylaVeTahsilEt(id, istek.items());
    }

    @GetMapping("/categories")
    public List<KategoriCevabi> hizmetKategorileri() {
        return kategoriService.hizmetKategorileri();
    }
}
