package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.AccountDeleteRequest;
import com.ustamnerede.backend.entity.Address;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.repository.AddressRepository;
import com.ustamnerede.backend.repository.BookingRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kullanıcının kendi hesabını silmesi (Google Play / App Store zorunluluğu).
 *
 * Kayıtlar fiziksel olarak silinmez, kişisel veriler geri dönüşsüz anonimleştirilir:
 * randevu ve değerlendirmeler karşı tarafın geçmişinde ve ustanın puan ortalamasında
 * tutarlı kalır, ama silinen kişiye ait ad, e-posta, telefon ve açık adres kalmaz.
 * E-posta serbest kalır; kişi isterse aynı adresle yeniden kayıt olabilir.
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    static final String DELETED_FIRST_NAME = "Silinmiş";
    static final String DELETED_LAST_NAME = "Kullanıcı";
    private static final String DELETED_TEXT = "Hesap silindi";
    private static final String CANCEL_REASON = "Hesap sahibi hesabını sildi.";

    private final CurrentUserService currentUserService;
    private final BookingRepository bookingRepository;
    private final AddressRepository addressRepository;
    private final ProviderProfileRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Transactional
    public void deleteMine(AccountDeleteRequest request) {
        User user = currentUserService.requireUser();
        if (user.getRole() == Role.ADMIN) {
            throw ApiException.forbidden("Yönetici hesabı uygulama üzerinden silinemez.");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.badRequest("password", "Şifre hatalı.");
        }
        LocalDateTime now = LocalDateTime.now(clock);

        // Müşteri tarafı: aktif randevular iptal edilir, adresler ve randevudaki adres kopyaları anonimleşir.
        for (Address address : addressRepository.findAllByUserId(user.getId())) {
            address.setTitle(DELETED_TEXT);
            address.setAddressLine(DELETED_TEXT);
            address.setDefaultAddress(false);
            address.setActive(false);
        }
        for (Booking booking : bookingRepository.findAllByCustomerId(user.getId())) {
            if (BookingStatus.ACTIVE.contains(booking.getStatus())) {
                booking.setStatus(BookingStatus.CANCELLED);
                booking.setCancelReason(CANCEL_REASON);
                booking.setCancelledAt(now);
            }
            booking.applyAddressSnapshot(booking.getAddress());
        }

        // Usta tarafı: profil listeden kalkar, bekleyen talepler reddedilir, onaylılar iptal edilir.
        providerRepository.findByUserId(user.getId()).ifPresent(profile -> {
            for (Booking booking : bookingRepository.findAllByProviderIdAndStatusIn(profile.getId(), BookingStatus.ACTIVE)) {
                booking.setStatus(booking.getStatus() == BookingStatus.PENDING ? BookingStatus.REJECTED : BookingStatus.CANCELLED);
                booking.setCancelReason(CANCEL_REASON);
                booking.setCancelledAt(now);
            }
            profile.setApproved(false);
            profile.setAvailable(false);
            profile.setHeadline(null);
            profile.setPhotoUrl(null);
            profile.setBio(null);
            profile.setDistrict(null);
        });

        // Kişisel bilgiler: ad, e-posta, telefon ve şifre kalıcı olarak değiştirilir; hesap kapatılır.
        user.setFirstName(DELETED_FIRST_NAME);
        user.setLastName(DELETED_LAST_NAME);
        user.setEmail("silindi-" + user.getId() + "-" + UUID.randomUUID() + "@silindi.invalid");
        user.setPhone(null);
        user.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setEnabled(false);
        bookingRepository.flush();
    }
}
