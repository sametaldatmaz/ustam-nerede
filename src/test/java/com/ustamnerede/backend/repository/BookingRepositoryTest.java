package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Address;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BookingRepositoryTest extends RepositoryTestSupport {

    private static final LocalDateTime TEN_AM = LocalDateTime.of(2030, 5, 10, 10, 0);

    @Autowired
    private BookingRepository bookingRepository;

    private User customer;
    private ProviderProfile provider;
    private Category category;

    @BeforeEach
    void setUp() {
        category = persistCategory("Test Tesisat");
        provider = persistProvider("Test Şehri", true, category);
        customer = persistUser(Role.CUSTOMER);
    }

    @Test
    void detectsConflictInsideTimeWindow() {
        persistBooking(customer, provider, category, TEN_AM, BookingStatus.CONFIRMED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusMinutes(59), TEN_AM.plusMinutes(59), null)).isTrue();
        assertThat(conflictBetween(TEN_AM.plusHours(1), TEN_AM.plusHours(3), null)).isFalse();
    }

    @Test
    void cancelledAndRejectedBookingsDoNotBlockTheSlot() {
        persistBooking(customer, provider, category, TEN_AM, BookingStatus.CANCELLED);
        persistBooking(customer, provider, category, TEN_AM, BookingStatus.REJECTED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), null)).isFalse();
    }

    @Test
    void bookingDoesNotConflictWithItself() {
        Booking booking = persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), booking.getId())).isFalse();
    }

    @Test
    void otherProvidersBookingsDoNotConflict() {
        ProviderProfile otherProvider = persistProvider("Test Şehri", true, category);
        persistBooking(customer, otherProvider, category, TEN_AM, BookingStatus.CONFIRMED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), null)).isFalse();
    }

    @Test
    void keepsAddressSnapshotWhenAddressIsEditedLater() {
        Booking booking = persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        em.flush();

        Address address = booking.getAddress();
        address.setAddressLine("Yeni Sokak No:99");
        address.setActive(false);
        em.flush();
        em.clear();

        Booking reloaded = em.find(Booking.class, booking.getId());
        assertThat(reloaded.getAddressLine()).isEqualTo("Moda Cad. No:1");
        assertThat(reloaded.getAddressCity()).isEqualTo("İstanbul");
        assertThat(reloaded.getAddressDistrict()).isEqualTo("Kadıköy");
    }

    @Test
    void listsOnlyOwnBookingsForCustomerAndProvider() {
        User otherCustomer = persistUser(Role.CUSTOMER);
        ProviderProfile otherProvider = persistProvider("Test Şehri", true, category);
        Booking mine = persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        Booking notMine = persistBooking(otherCustomer, otherProvider, category, TEN_AM, BookingStatus.PENDING);
        em.flush();

        assertThat(bookingRepository.findAllByCustomerId(customer.getId(), Pageable.unpaged()))
                .containsExactly(mine).doesNotContain(notMine);
        assertThat(bookingRepository.findAllByProviderId(provider.getId(), Pageable.unpaged()))
                .containsExactly(mine).doesNotContain(notMine);
    }

    @Test
    void filtersProviderBookingsByStatus() {
        persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        Booking completed = persistBooking(customer, provider, category, TEN_AM.minusDays(3), BookingStatus.COMPLETED);
        em.flush();

        assertThat(bookingRepository.findAllByProviderIdAndStatus(
                provider.getId(), BookingStatus.COMPLETED, Pageable.unpaged()))
                .containsExactly(completed);
    }

    @Test
    void incrementsVersionOnUpdate() {
        Booking booking = persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        em.flush();
        long initialVersion = booking.getVersion();

        booking.setStatus(BookingStatus.CONFIRMED);
        em.flush();

        assertThat(booking.getVersion()).isEqualTo(initialVersion + 1);
    }

    @Test
    void loadsDetailedBooking() {
        Booking booking = persistBooking(customer, provider, category, TEN_AM, BookingStatus.PENDING);
        em.flush();
        em.clear();

        assertThat(bookingRepository.findDetailedById(booking.getId()))
                .hasValueSatisfying(found -> {
                    assertThat(found.getCustomer().getId()).isEqualTo(customer.getId());
                    assertThat(found.getProvider().getUser().getId()).isEqualTo(provider.getUser().getId());
                });
    }

    private boolean conflictBetween(LocalDateTime from, LocalDateTime to, Long excludeId) {
        return bookingRepository.existsConflict(provider.getId(), BookingStatus.ACTIVE, from, to, excludeId);
    }
}
