package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * İlk yönetici hesabını oluşturur. Kayıt formundan ADMIN oluşturulamadığı için tek yol budur.
 * Hesap yalnızca bu e-postayla kullanıcı yoksa eklenir; sonraki açılışlarda hiçbir şey yapmaz.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminAccountInitializer implements ApplicationRunner {

    private final AppProperties properties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppProperties.Admin admin = properties.admin();
        if (admin == null || isBlank(admin.email()) || isBlank(admin.password())) {
            return;
        }
        String email = InputNormalizer.email(admin.email());
        if (userRepository.existsByEmail(email)) {
            return;
        }
        if (admin.password().length() < 12) {
            log.warn("app.admin.password en az 12 karakter olmalı; yönetici hesabı oluşturulmadı.");
            return;
        }
        User user = new User();
        user.setFirstName("Sistem");
        user.setLastName("Yöneticisi");
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(admin.password()));
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        log.info("İlk yönetici hesabı oluşturuldu: {}", email);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
