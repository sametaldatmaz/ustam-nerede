package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.LoginRequest;
import com.ustamnerede.backend.dto.request.RegisterRequest;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.UserRepository;
import com.ustamnerede.backend.security.CurrentUserService;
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
    private UserRepository userRepository;
    @Mock
    private ProviderProfileRepository providerRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private CurrentUserService currentUserService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenAnswer(call -> "HASH(" + call.getArgument(0) + ")");
        authService = new AuthService(userRepository, providerRepository, passwordEncoder, jwtService, currentUserService);
    }

    @Test
    void rejectsAdminRegistration() {
        assertThatThrownBy(() -> authService.register(request(Role.ADMIN, null)))
                .isInstanceOf(ApiException.class)
                .extracting(ex -> ((ApiException) ex).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void storesOnlyPasswordHashAndNormalizedEmail() {
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(jwtService.issue(any())).thenReturn(new JwtService.IssuedToken("token", Instant.now()));

        authService.register(request(Role.CUSTOMER, null));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASH(Gizli1234)").isNotEqualTo("Gizli1234");
        assertThat(saved.getValue().getEmail()).isEqualTo("ali.yilmaz@ornek.com");
        assertThat(saved.getValue().getPhone()).isEqualTo("05321234567");
    }

    @Test
    void providerRegistrationRequiresCity() {
        assertThatThrownBy(() -> authService.register(request(Role.PROVIDER, "  ")))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("ili");
    }

    @Test
    void duplicateEmailIsRejected() {
        when(userRepository.existsByEmail("ali.yilmaz@ornek.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request(Role.CUSTOMER, null)))
                .isInstanceOf(ApiException.class)
                .extracting(ex -> ((ApiException) ex).getStatus())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void loginWithUnknownEmailStillComparesPasswordAndFailsGenerically() {
        when(userRepository.findByEmail("yok@ornek.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("yok@ornek.com", "Gizli1234")))
                .isInstanceOf(ApiException.class)
                .hasMessage("E-posta veya şifre hatalı.");
        verify(passwordEncoder).matches(eq("Gizli1234"), anyString());
    }

    private static RegisterRequest request(Role role, String city) {
        return new RegisterRequest("Ali", "Yılmaz", " Ali.Yilmaz@Ornek.com ", "0532 123 45 67", "Gizli1234", role, city, null);
    }
}
