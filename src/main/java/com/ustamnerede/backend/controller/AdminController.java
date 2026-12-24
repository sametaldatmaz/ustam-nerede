package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.AdminOnayIstegi;
import com.ustamnerede.backend.dto.request.AdminOdemeCozumIstegi;
import com.ustamnerede.backend.dto.request.BasvuruRetIstegi;
import com.ustamnerede.backend.dto.response.AdminBasvuruCevabi;
import com.ustamnerede.backend.dto.response.AdminUstaCevabi;
import com.ustamnerede.backend.dto.response.AdminOzetCevabi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.dto.response.SayfaCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.entity.UstaBelgesi;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.BelgeTuru;
import com.ustamnerede.backend.entity.enums.Rol;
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
import org.springframework.web.bind.annotation.RequestParam;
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
    public AdminOzetCevabi ozet() {
        return adminService.ozet();
    }

    @GetMapping("/users")
    public SayfaCevabi<KullaniciCevabi> kullanicilar(@RequestParam(required = false) Rol role,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return adminService.kullanicilar(role, page, size);
    }

    @PutMapping("/users/{id}/enabled")
    public KullaniciCevabi kullaniciAktiflikDegistir(@PathVariable Long id, @Valid @RequestBody AdminOnayIstegi istek) {
        return adminService.kullaniciAktiflikDegistir(id, istek.value());
    }

    @GetMapping("/providers")
    public SayfaCevabi<AdminUstaCevabi> ustalar(@RequestParam(required = false) Boolean approved,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return adminService.ustalar(approved, page, size);
    }

    @PutMapping("/providers/{id}/approval")
    public AdminUstaCevabi ustaOnayla(@PathVariable Long id, @Valid @RequestBody AdminOnayIstegi istek) {
        return adminService.ustaOnayla(id, istek.value());
    }

    @GetMapping("/applications")
    public SayfaCevabi<AdminBasvuruCevabi> basvurular(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size) {
        return basvuruService.bekleyenBasvurular(page, size);
    }

    @GetMapping("/providers/{id}/application")
    public AdminBasvuruCevabi basvuruGetir(@PathVariable Long id) {
        return basvuruService.basvuruGetir(id);
    }

    @PutMapping("/providers/{id}/rejection")
    public AdminBasvuruCevabi basvuruReddet(@PathVariable Long id,
                                                      @Valid @RequestBody BasvuruRetIstegi istek) {
        return basvuruService.basvuruReddet(id, istek.reason());
    }

    @GetMapping("/providers/{id}/documents/{type}")
    public ResponseEntity<byte[]> belgeGetir(@PathVariable Long id, @PathVariable BelgeTuru type) {
        UstaBelgesi belge = basvuruService.belgeGetir(id, type);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(belge.getContentType()))
                .body(belge.getData());
    }

    @GetMapping("/bookings")
    public SayfaCevabi<RandevuCevabi> randevular(@RequestParam(required = false) RandevuDurumu status,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return adminService.randevular(status, page, size);
    }

    @GetMapping("/payments/issues")
    public SayfaCevabi<RandevuCevabi> odemeSorunlari(@RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return odemeService.odemeSorunlari(page, size);
    }

    @PostMapping("/payments/bookings/{id}/resolve")
    public RandevuCevabi odemeSorunuCoz(@PathVariable Long id, @Valid @RequestBody AdminOdemeCozumIstegi istek) {
        return odemeService.itirazCoz(id, istek.items());
    }

    @GetMapping("/categories")
    public List<KategoriCevabi> kategoriler() {
        return kategoriService.tumKategoriler();
    }
}
