package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.Review;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private ReviewRepository reviewRepository;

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
    void allowsOnlyOneReviewPerBooking() {
        Booking booking = completedBooking();
        persistReview(booking, 5);
        em.flush();

        assertThat(reviewRepository.existsByBookingId(booking.getId())).isTrue();

        // IDENTITY anahtarda INSERT persist anında çalışır; bu yüzden ikisi birlikte sarılır.
        assertThatThrownBy(() -> {
            persistReview(booking, 4);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsRatingOutsideOneToFive() {
        Booking booking = completedBooking();

        assertThatThrownBy(() -> {
            persistReview(booking, 6);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsZeroRating() {
        Booking booking = completedBooking();

        assertThatThrownBy(() -> {
            persistReview(booking, 0);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void summarizesProviderRating() {
        persistReview(completedBooking(), 5);
        persistReview(completedBooking(), 4);
        persistReview(completedBooking(), 3);
        em.flush();

        RatingSummary summary = reviewRepository.summarizeByProviderId(provider.getId());

        assertThat(summary.count()).isEqualTo(3);
        assertThat(summary.average()).isEqualTo(4.0);
        assertThat(reviewRepository.findAllByProviderId(provider.getId(), Pageable.unpaged())).hasSize(3);
    }

    @Test
    void summaryIsZeroWhenProviderHasNoReviews() {
        RatingSummary summary = reviewRepository.summarizeByProviderId(provider.getId());

        assertThat(summary.count()).isZero();
        assertThat(summary.average()).isZero();
    }

    private Booking completedBooking() {
        return persistBooking(customer, provider, category, LocalDateTime.of(2030, 1, 1, 10, 0), BookingStatus.COMPLETED);
    }

    private void persistReview(Booking booking, int rating) {
        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(customer);
        review.setProvider(provider);
        review.setRating(rating);
        review.setComment("Test yorumu");
        em.persist(review);
    }
}
