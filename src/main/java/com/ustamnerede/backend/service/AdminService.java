package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.response.AdminProviderResponse;
import com.ustamnerede.backend.dto.response.AdminStatsResponse;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.BookingRepository;
import com.ustamnerede.backend.repository.CategoryRepository;
import com.ustamnerede.backend.repository.ProviderApplicationRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.ReviewRepository;
import com.ustamnerede.backend.repository.StatusCount;
import com.ustamnerede.backend.repository.UserRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Sort NEWEST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final UserRepository userRepository;
    private final ProviderProfileRepository providerRepository;
    private final ProviderApplicationRepository applicationRepository;
    private final BookingRepository bookingRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        Map<BookingStatus, Long> byStatus = new EnumMap<>(BookingStatus.class);
        for (BookingStatus status : BookingStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (StatusCount count : bookingRepository.countByStatus()) {
            byStatus.put(count.status(), count.count());
        }
        return new AdminStatsResponse(
                userRepository.count(),
                userRepository.countByRole(Role.CUSTOMER),
                userRepository.countByRole(Role.PROVIDER),
                providerRepository.countByApprovedFalse(),
                bookingRepository.count(),
                byStatus,
                categoryRepository.findAllByActiveTrueOrderByNameAsc().size(),
                reviewRepository.count());
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> users(Role role, int page, int size) {
        var pageable = Paging.of(page, size, NEWEST);
        Page<User> users = role == null ? userRepository.findAll(pageable) : userRepository.findAllByRole(role, pageable);
        return PageResponse.of(users, user -> DtoMapper.toUser(user, null));
    }

    @Transactional
    public UserResponse setUserEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("Kullanıcı bulunamadı."));
        if (user.getId().equals(currentUserService.currentUserId())) {
            throw ApiException.badRequest("Kendi hesabınızı devre dışı bırakamazsınız.");
        }
        if (user.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("Yönetici hesapları bu ekrandan devre dışı bırakılamaz.");
        }
        user.setEnabled(enabled);
        return DtoMapper.toUser(user, null);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminProviderResponse> providers(Boolean approved, int page, int size) {
        return PageResponse.of(providerRepository.findAllForAdmin(approved, Paging.of(page, size, NEWEST)),
                DtoMapper::toAdminProvider);
    }

    @Transactional
    public AdminProviderResponse setProviderApproved(Long providerId, boolean approved) {
        ProviderProfile provider = providerRepository.findById(providerId)
                .orElseThrow(() -> ApiException.notFound("Usta bulunamadı."));
        provider.setApproved(approved);
        if (approved) {
            applicationRepository.findById(providerId).ifPresent(application -> application.setReviewNote(null));
        }
        return DtoMapper.toAdminProvider(provider);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> bookings(BookingStatus status, int page, int size) {
        Page<com.ustamnerede.backend.entity.Booking> bookings =
                bookingRepository.findAllForAdmin(status, Paging.of(page, size, NEWEST));
        Set<Long> reviewed = bookings.isEmpty() ? Set.of()
                : reviewRepository.findReviewedBookingIds(bookings.map(b -> b.getId()).getContent());
        return PageResponse.of(bookings,
                booking -> DtoMapper.toBooking(booking, DtoMapper.Viewer.ADMIN, reviewed.contains(booking.getId())));
    }
}
