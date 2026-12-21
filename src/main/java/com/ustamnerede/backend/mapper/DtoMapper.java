package com.ustamnerede.backend.mapper;

import com.ustamnerede.backend.dto.response.AdminProviderResponse;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.CategoryResponse;
import com.ustamnerede.backend.dto.response.CategorySummary;
import com.ustamnerede.backend.dto.response.ProviderResponse;
import com.ustamnerede.backend.dto.response.ReviewResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.Review;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;

import java.util.List;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Entity -> DTO dönüşümleri. Entity'ler hiçbir zaman doğrudan API yanıtı olmaz.
 * Tüm metotlar açık bir transaction içinde çağrılmalıdır (lazy ilişkiler okunur).
 */
public final class DtoMapper {

    /** Telefon ve açık adresin karşı tarafa gösterildiği durumlar. */
    private static final Set<BookingStatus> CONTACT_VISIBLE = EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.COMPLETED);

    /** Randevuyu kimin görüntülediği; gizlilik kuralları buna göre uygulanır. */
    public enum Viewer { CUSTOMER, PROVIDER, ADMIN }

    private DtoMapper() {
    }

    public static UserResponse toUser(User user, Long providerProfileId) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhone(),
                user.getRole(), user.isEnabled(), user.getCreatedAt(), providerProfileId);
    }

    public static CategoryResponse toCategory(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(),
                category.getIconUrl(), category.isActive());
    }

    public static CategorySummary toCategorySummary(Category category) {
        return new CategorySummary(category.getId(), category.getName());
    }

    public static ProviderResponse toProvider(ProviderProfile provider) {
        User user = provider.getUser();
        return new ProviderResponse(provider.getId(), user.getFirstName(), user.getLastName(), provider.getHeadline(),
                provider.getPhotoUrl(), provider.getBio(), provider.getCity(), provider.getDistrict(),
                provider.getExperienceYears(), provider.getAverageRating(), provider.getReviewCount(),
                provider.isAvailable(),
                provider.getCategories().stream()
                        .filter(Category::isActive)
                        .sorted(Comparator.comparing(Category::getName))
                        .map(DtoMapper::toCategorySummary)
                        .toList());
    }

    public static AdminProviderResponse toAdminProvider(ProviderProfile provider) {
        User user = provider.getUser();
        return new AdminProviderResponse(toProvider(provider), user.getId(), user.getEmail(), user.getPhone(),
                provider.isApproved(), user.isEnabled(), provider.getCreatedAt());
    }

    public static ReviewResponse toReview(Review review) {
        User customer = review.getCustomer();
        return new ReviewResponse(review.getId(), review.getBooking().getId(), review.getRating(), review.getComment(),
                shortName(customer), review.getCreatedAt());
    }

    public static BookingResponse toBooking(Booking booking, Viewer viewer, boolean reviewed) {
        boolean contactVisible = viewer == Viewer.ADMIN || CONTACT_VISIBLE.contains(booking.getStatus());
        ProviderProfile provider = booking.getProvider();
        User providerUser = provider.getUser();
        User customer = booking.getCustomer();

        BookingResponse.Party providerParty = new BookingResponse.Party(provider.getId(), fullName(providerUser),
                provider.getHeadline(), provider.getPhotoUrl(),
                viewer == Viewer.PROVIDER || contactVisible ? providerUser.getPhone() : null);

        BookingResponse.Party customerParty = new BookingResponse.Party(customer.getId(),
                viewer == Viewer.CUSTOMER || contactVisible ? fullName(customer) : shortName(customer), null, null,
                viewer == Viewer.CUSTOMER || contactVisible ? customer.getPhone() : null);

        BookingResponse.Address address = new BookingResponse.Address(booking.getAddressCity(), booking.getAddressDistrict(),
                viewer == Viewer.CUSTOMER || contactVisible ? booking.getAddressLine() : null);

        return new BookingResponse(booking.getId(), booking.getStatus(), booking.getScheduledAt(), booking.getDescription(),
                booking.getCancelReason(), booking.getCreatedAt(), booking.getCancelledAt(), booking.getCompletedAt(),
                toCategorySummary(booking.getCategory()), providerParty, customerParty, address, reviewed,
                toPaymentInfo(booking));
    }

    private static BookingResponse.PaymentInfo toPaymentInfo(Booking booking) {
        List<BookingResponse.PriceItem> items = booking.getPriceItems().stream()
                .map(item -> new BookingResponse.PriceItem(item.getDescription(), item.getAmount()))
                .toList();
        return new BookingResponse.PaymentInfo(booking.getPaymentStatus(), booking.getDepositAmount(),
                booking.getTotalAmount(), booking.remainingAmount(), items, booking.getChargeDueAt(),
                booking.getPaidAt(), booking.getPaymentNote(), booking.getCardToken() != null);
    }

    private static String fullName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }

    /** "Ahmet Yılmaz" -> "Ahmet Y." */
    public static String shortName(User user) {
        String last = user.getLastName();
        String initial = last == null || last.isBlank() ? "" : " " + last.substring(0, 1).toUpperCase(Locale.forLanguageTag("tr")) + ".";
        return user.getFirstName() + initial;
    }
}
