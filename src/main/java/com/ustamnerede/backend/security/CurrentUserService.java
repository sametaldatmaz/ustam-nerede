package com.ustamnerede.backend.security;

import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * Oturumdaki kullanıcıyı token'dan (subject = kullanıcı id) bulur.
 * Kullanıcı her istekte veritabanından okunur; admin hesabı kapattıysa token geçerli olsa bile erişim kesilir.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;
    private final ProviderProfileRepository providerRepository;

    public Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            return Long.valueOf(jwt.getToken().getSubject());
        }
        throw ApiException.unauthorized("Bu işlem için giriş yapmanız gerekiyor.");
    }

    public User requireUser() {
        User user = userRepository.findById(currentUserId())
                .orElseThrow(() -> ApiException.unauthorized("Oturumunuz geçersiz. Lütfen tekrar giriş yapın."));
        if (!user.isEnabled()) {
            throw ApiException.forbidden("Hesabınız yönetici tarafından devre dışı bırakıldı.");
        }
        return user;
    }

    public ProviderProfile requireProviderProfile() {
        User user = requireUser();
        return providerRepository.findByUserId(user.getId())
                .orElseThrow(() -> ApiException.forbidden("Bu işlem yalnızca usta hesapları içindir."));
    }
}
