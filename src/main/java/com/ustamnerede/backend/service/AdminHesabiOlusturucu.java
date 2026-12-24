package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.repository.KullaniciRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminHesabiOlusturucu implements ApplicationRunner {

    private final AppProperties ayarlar;
    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppProperties.Admin admin = ayarlar.admin();
        if (admin == null || bosMu(admin.email()) || bosMu(admin.password())) {
            return;
        }
        String eposta = GirdiDuzenleyici.epostaDuzenle(admin.email());
        if (kullaniciRepository.existsByEmail(eposta)) {
            return;
        }
        if (admin.password().length() < 12) {
            log.warn("app.admin.password en az 12 karakter olmalı; yönetici hesabı oluşturulmadı.");
            return;
        }
        Kullanici kullanici = new Kullanici();
        kullanici.setFirstName("Sistem");
        kullanici.setLastName("Yöneticisi");
        kullanici.setEmail(eposta);
        kullanici.setPasswordHash(passwordEncoder.encode(admin.password()));
        kullanici.setRole(Rol.ADMIN);
        kullaniciRepository.save(kullanici);
        log.info("İlk yönetici hesabı oluşturuldu: {}", eposta);
    }

    private static boolean bosMu(String value) {
        return value == null || value.isBlank();
    }
}
