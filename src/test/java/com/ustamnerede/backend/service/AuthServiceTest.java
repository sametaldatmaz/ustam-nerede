package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.GirisIstegi;
import com.ustamnerede.backend.dto.request.KayitIstegi;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.KullaniciRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import com.ustamnerede.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private KullaniciRepository kullaniciRepository;
    @Mock
    private UstaRepository ustaRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AktifKullaniciService aktifKullaniciService;

    private GirisService girisService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenAnswer(call -> "HASH(" + call.getArgument(0) + ")");
        girisService = new GirisService(kullaniciRepository, ustaRepository, passwordEncoder, jwtService, aktifKullaniciService);
    }

    @Test
    void rejectsAdminRegistration() {
        assertThatThrownBy(() -> girisService.kayitOl(request(Rol.ADMIN, null)))
                .isInstanceOf(ApiHatasi.class)
                .extracting(ex -> ((ApiHatasi) ex).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(kullaniciRepository, never()).saveAndFlush(any());
    }

    @Test
    void storesOnlyPasswordHashAndNormalizedEmail() {
        when(kullaniciRepository.saveAndFlush(any(Kullanici.class))).thenAnswer(call -> call.getArgument(0));
        when(jwtService.tokenUret(any())).thenReturn(new JwtService.IssuedToken("token", Instant.now()));

        girisService.kayitOl(request(Rol.CUSTOMER, null));

        ArgumentCaptor<Kullanici> saved = ArgumentCaptor.forClass(Kullanici.class);
        verify(kullaniciRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASH(Gizli1234)").isNotEqualTo("Gizli1234");
        assertThat(saved.getValue().getEmail()).isEqualTo("ali.yilmaz@ornek.com");
        assertThat(saved.getValue().getPhone()).isEqualTo("05321234567");
    }

    @Test
    void providerRegistrationRequiresCity() {
        assertThatThrownBy(() -> girisService.kayitOl(request(Rol.PROVIDER, "  ")))
                .isInstanceOf(ApiHatasi.class)
                .hasMessageContaining("ili");
    }

    @Test
    void duplicateEmailIsRejected() {
        when(kullaniciRepository.existsByEmail("ali.yilmaz@ornek.com")).thenReturn(true);

        assertThatThrownBy(() -> girisService.kayitOl(request(Rol.CUSTOMER, null)))
                .isInstanceOf(ApiHatasi.class)
                .extracting(ex -> ((ApiHatasi) ex).getStatus())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void loginWithUnknownEmailStillComparesPasswordAndFailsGenerically() {
        when(kullaniciRepository.findByEmail("yok@ornek.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> girisService.girisYap(new GirisIstegi("yok@ornek.com", "Gizli1234")))
                .isInstanceOf(ApiHatasi.class)
                .hasMessage("E-posta veya şifre hatalı.");
        verify(passwordEncoder).matches(eq("Gizli1234"), anyString());
    }

    private static KayitIstegi request(Rol role, String il) {
        return new KayitIstegi("Ali", "Yılmaz", " Ali.Yilmaz@Ornek.com ", "0532 123 45 67", "Gizli1234", role, il, null);
    }
}
