package com.ustamnerede.backend.service;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.BookingCancelRequest;
import com.ustamnerede.backend.dto.request.BookingCreateRequest;
import com.ustamnerede.backend.dto.request.BookingStatusUpdateRequest;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.entity.Address;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.mapper.DtoMapper.Viewer;
import com.ustamnerede.backend.repository.AddressRepository;
import com.ustamnerede.backend.repository.BookingRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.ReviewRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Randevu iş kuralları. Müşteri ustayı doğrudan seçer; teklif/fiyat akışı yoktur.
 * Müşteri bilgisi her zaman oturumdan alınır, istek gövdesinden alınmaz.
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("scheduledAt"), Sort.Order.desc("id"));
    private static final Set<BookingStatus> PROVIDER_TARGETS =
            EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.REJECTED, BookingStatus.COMPLETED);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr"));

    private final BookingRepository bookingRepository;
    private final ProviderProfileRepository providerRepository;
    private final AddressRepository addressRepository;
    private final ReviewRepository reviewRepository;
    private final CurrentUserService currentUserService;
    private final AppProperties properties;
    private final PaymentService paymentService;
    private final Clock clock;

    @Transactional
    public BookingResponse create(BookingCreateRequest request) {
        User customer = currentUserService.requireUser();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime scheduledAt = request.scheduledAt();

        if (!scheduledAt.isAfter(now)) {
            throw ApiException.badRequest("scheduledAt", "Geçmiş bir tarih veya saat için randevu oluşturulamaz.");
        }
        if (scheduledAt.isAfter(now.plusDays(properties.booking().maxDaysAhead()))) {
            throw ApiException.badRequest("scheduledAt",
                    "En fazla %d gün sonrası için randevu alınabilir.".formatted(properties.booking().maxDaysAhead()));
        }

        // Satır kilidi: aynı ustaya aynı anda gelen talepler sırayla işlenir, çakışma kontrolü atlanamaz.
        ProviderProfile provider = providerRepository.findByIdForUpdate(request.providerId())
                .filter(p -> p.isApproved() && p.getUser().isEnabled())
                .orElseThrow(() -> ApiException.notFound("Usta bulunamadı."));
        if (provider.getUser().getId().equals(customer.getId())) {
            throw ApiException.badRequest("Kendinize randevu oluşturamazsınız.");
        }
        if (!provider.isAvailable()) {
            throw ApiException.conflict("Bu usta şu anda yeni randevu kabul etmiyor.");
        }
        Category category = provider.getCategories().stream()
                .filter(c -> c.getId().equals(request.categoryId()) && c.isActive())
                .findFirst()
                .orElseThrow(() -> ApiException.badRequest("categoryId", "Seçilen hizmet bu ustanın kategorileri arasında değil."));

        ensureNoConflict(provider, scheduledAt, BookingStatus.ACTIVE, null);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setProvider(provider);
        booking.setCategory(category);
        booking.applyAddressSnapshot(findOrCreateAddress(customer, request));
        booking.setScheduledAt(scheduledAt);
        booking.setDescription(request.description().trim());
        booking.setStatus(BookingStatus.PENDING);
        paymentService.prepareNewBooking(booking, customer, request.paymentTermsAccepted());
        bookingRepository.saveAndFlush(booking);
        return DtoMapper.toBooking(booking, Viewer.CUSTOMER, false);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> listMine(int page, int size) {
        User customer = currentUserService.requireUser();
        return toPage(bookingRepository.findAllByCustomerId(customer.getId(), Paging.of(page, size, NEWEST_FIRST)), Viewer.CUSTOMER);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> listForProvider(BookingStatus status, int page, int size) {
        ProviderProfile provider = currentUserService.requireProviderProfile();
        var pageable = Paging.of(page, size, NEWEST_FIRST);
        Page<Booking> bookings = status == null
                ? bookingRepository.findAllByProviderId(provider.getId(), pageable)
                : bookingRepository.findAllByProviderIdAndStatus(provider.getId(), status, pageable);
        return toPage(bookings, Viewer.PROVIDER);
    }

    /** Randevu yalnızca müşterisi, ustası veya yönetici tarafından görüntülenebilir. */
    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        User user = currentUserService.requireUser();
        Booking booking = findBooking(id);
        Viewer viewer = viewerOf(booking, user);
        return DtoMapper.toBooking(booking, viewer, reviewRepository.existsByBookingId(booking.getId()));
    }

    @Transactional
    public BookingResponse updateStatus(Long id, BookingStatusUpdateRequest request) {
        ProviderProfile me = currentUserService.requireProviderProfile();
        Booking booking = findBooking(id);
        if (!booking.getProvider().getId().equals(me.getId())) {
            throw ApiException.forbidden("Bu randevu size ait değil.");
        }
        BookingStatus target = request.status();
        if (!PROVIDER_TARGETS.contains(target)) {
            throw ApiException.badRequest("status", "Usta randevuyu yalnızca onaylayabilir, reddedebilir veya tamamlandı olarak işaretleyebilir.");
        }
        ensureTransition(booking, target);
        LocalDateTime now = LocalDateTime.now(clock);

        switch (target) {
            case CONFIRMED -> {
                if (!booking.getScheduledAt().isAfter(now)) {
                    throw ApiException.conflict("Saati geçmiş bir randevu onaylanamaz.");
                }
                paymentService.ensureDepositPaid(booking);
                providerRepository.findByIdForUpdate(me.getId());
                ensureNoConflict(me, booking.getScheduledAt(), EnumSet.of(BookingStatus.CONFIRMED), booking.getId());
            }
            case REJECTED -> {
                paymentService.refundDepositIfPaid(booking);
                booking.setCancelReason(InputNormalizer.text(request.reason()));
            }
            case COMPLETED -> {
                if (booking.getScheduledAt().isAfter(now)) {
                    throw ApiException.conflict("Randevu saati gelmeden tamamlandı olarak işaretlenemez.");
                }
                paymentService.submitPrice(booking, request.items());
                booking.setCompletedAt(now);
            }
            default -> throw new IllegalStateException("Beklenmeyen durum: " + target);
        }
        booking.setStatus(target);
        bookingRepository.flush();
        return DtoMapper.toBooking(booking, Viewer.PROVIDER, false);
    }

    @Transactional
    public BookingResponse cancel(Long id, BookingCancelRequest request) {
        User customer = currentUserService.requireUser();
        Booking booking = findBooking(id);
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("Bu randevu size ait değil.");
        }
        ensureTransition(booking, BookingStatus.CANCELLED);
        LocalDateTime now = LocalDateTime.now(clock);
        if (!booking.getScheduledAt().isAfter(now)) {
            throw ApiException.conflict("Saati geçmiş bir randevu iptal edilemez.");
        }
        paymentService.refundDepositIfPaid(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelReason(InputNormalizer.text(request == null ? null : request.reason()));
        booking.setCancelledAt(now);
        bookingRepository.flush();
        return DtoMapper.toBooking(booking, Viewer.CUSTOMER, false);
    }

    private void ensureNoConflict(ProviderProfile provider, LocalDateTime at, Set<BookingStatus> statuses, Long excludeId) {
        int slot = properties.booking().slotHours();
        if (bookingRepository.existsConflict(provider.getId(), statuses, at.minusHours(slot), at.plusHours(slot), excludeId)) {
            throw ApiException.conflict("scheduledAt",
                    "Ustanın %s civarında başka bir randevusu var. Lütfen en az %d saat farklı bir zaman seçin."
                            .formatted(at.format(TIME), slot));
        }
    }

    private static void ensureTransition(Booking booking, BookingStatus target) {
        if (!booking.getStatus().canTransitionTo(target)) {
            throw ApiException.conflict("Randevu \"%s\" durumundayken \"%s\" yapılamaz."
                    .formatted(label(booking.getStatus()), label(target)));
        }
    }

    private Address findOrCreateAddress(User customer, BookingCreateRequest request) {
        String city = request.city().trim();
        String district = request.district().trim();
        String line = request.addressLine().trim();
        return addressRepository.findFirstByUserIdAndCityAndDistrictAndAddressLineAndActiveTrue(customer.getId(), city, district, line)
                .orElseGet(() -> {
                    Address address = new Address();
                    address.setUser(customer);
                    address.setTitle("Randevu adresi");
                    address.setCity(city);
                    address.setDistrict(district);
                    address.setAddressLine(line);
                    return addressRepository.save(address);
                });
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findDetailedById(id).orElseThrow(() -> ApiException.notFound("Randevu bulunamadı."));
    }

    private static Viewer viewerOf(Booking booking, User user) {
        if (user.getRole() == Role.ADMIN) {
            return Viewer.ADMIN;
        }
        if (booking.getCustomer().getId().equals(user.getId())) {
            return Viewer.CUSTOMER;
        }
        if (booking.getProvider().getUser().getId().equals(user.getId())) {
            return Viewer.PROVIDER;
        }
        throw ApiException.forbidden("Bu randevuyu görüntüleme yetkiniz yok.");
    }

    private PageResponse<BookingResponse> toPage(Page<Booking> bookings, Viewer viewer) {
        Set<Long> reviewed = bookings.isEmpty() ? Set.of()
                : reviewRepository.findReviewedBookingIds(bookings.map(Booking::getId).getContent());
        return PageResponse.of(bookings, booking -> DtoMapper.toBooking(booking, viewer, reviewed.contains(booking.getId())));
    }

    static String label(BookingStatus status) {
        return switch (status) {
            case PENDING -> "Onay bekliyor";
            case CONFIRMED -> "Onaylandı";
            case REJECTED -> "Reddedildi";
            case COMPLETED -> "Tamamlandı";
            case CANCELLED -> "İptal edildi";
        };
    }
}
