package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.AccountUpdateRequest;
import com.ustamnerede.backend.dto.request.LoginRequest;
import com.ustamnerede.backend.dto.request.RegisterRequest;
import com.ustamnerede.backend.dto.response.AuthResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.UserRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import com.ustamnerede.backend.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ProviderProfileRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    private final String dummyHash;

    public AuthService(UserRepository userRepository, ProviderProfileRepository providerRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
        this.dummyHash = passwordEncoder.encode("ustam-nerede-dummy-password");
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw ApiException.badRequest("role", "Yönetici hesabı kayıt yoluyla oluşturulamaz.");
        }
        String email = InputNormalizer.email(request.email());
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("email", "Bu e-posta adresiyle kayıtlı bir hesap zaten var.");
        }
        String phone = InputNormalizer.phone(request.phone());
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("phone", "Bu telefon numarasıyla kayıtlı bir hesap zaten var.");
        }
        String city = InputNormalizer.text(request.city());
        if (request.role() == Role.PROVIDER && city == null) {
            throw ApiException.badRequest("city", "Usta hesabı için hizmet verdiğiniz ili seçin.");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());

        Long providerProfileId = null;
        try {
            userRepository.saveAndFlush(user);
            if (request.role() == Role.PROVIDER) {
                ProviderProfile profile = new ProviderProfile();
                profile.setUser(user);
                profile.setCity(city);
                profile.setDistrict(InputNormalizer.text(request.district()));
                providerProfileId = providerRepository.saveAndFlush(profile).getId();
            }
        } catch (DataIntegrityViolationException ex) {
            throw ApiException.conflict("email", "Bu e-posta veya telefonla kayıtlı bir hesap zaten var.");
        }
        return issueToken(user, providerProfileId);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Optional<User> found = userRepository.findByEmail(InputNormalizer.email(request.email()));
        boolean passwordMatches = passwordEncoder.matches(request.password(),
                found.map(User::getPasswordHash).orElse(dummyHash));
        if (found.isEmpty() || !passwordMatches) {
            throw ApiException.unauthorized("E-posta veya şifre hatalı.");
        }
        User user = found.get();
        if (!user.isEnabled()) {
            throw ApiException.forbidden("Hesabınız yönetici tarafından devre dışı bırakıldı.");
        }
        return issueToken(user, providerProfileIdOf(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me() {
        User user = currentUserService.requireUser();
        return DtoMapper.toUser(user, providerProfileIdOf(user));
    }

    @Transactional
    public UserResponse updateMe(AccountUpdateRequest request) {
        User user = currentUserService.requireUser();
        String phone = InputNormalizer.phone(request.phone());
        if (phone != null && !phone.equals(user.getPhone()) && userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("phone", "Bu telefon numarasıyla kayıtlı bir hesap zaten var.");
        }
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(phone);
        return DtoMapper.toUser(user, providerProfileIdOf(user));
    }

    private AuthResponse issueToken(User user, Long providerProfileId) {
        JwtService.IssuedToken token = jwtService.issue(user);
        return AuthResponse.bearer(token.value(), token.expiresAt(), DtoMapper.toUser(user, providerProfileId));
    }

    private Long providerProfileIdOf(User user) {
        if (user.getRole() != Role.PROVIDER) {
            return null;
        }
        return providerRepository.findByUserId(user.getId()).map(ProviderProfile::getId).orElse(null);
    }
}
