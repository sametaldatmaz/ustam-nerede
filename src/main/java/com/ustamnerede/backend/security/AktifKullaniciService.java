package com.ustamnerede.backend.security;

import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.KullaniciRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AktifKullaniciService {

    private final KullaniciRepository kullaniciRepository;
    private final UstaRepository ustaRepository;

    public Long aktifKullaniciId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            return Long.valueOf(jwt.getToken().getSubject());
        }
        throw ApiHatasi.girisGerekli("Bu işlem için giriş yapmanız gerekiyor.");
    }

    public Kullanici kullaniciGetir() {
        Kullanici kullanici = kullaniciRepository.findById(aktifKullaniciId())
                .orElseThrow(() -> ApiHatasi.girisGerekli("Oturumunuz geçersiz. Lütfen tekrar giriş yapın."));
        if (!kullanici.isEnabled()) {
            throw ApiHatasi.yetkiYok("Hesabınız yönetici tarafından devre dışı bırakıldı.");
        }
        return kullanici;
    }

    public Usta ustaProfiliGetir() {
        Kullanici kullanici = kullaniciGetir();
        return ustaRepository.findByUserId(kullanici.getId())
                .orElseThrow(() -> ApiHatasi.yetkiYok("Bu işlem yalnızca usta hesapları içindir."));
    }
}
