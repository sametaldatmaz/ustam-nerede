package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.ReviewCreateRequest;
import com.ustamnerede.backend.dto.response.ReviewResponse;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.Review;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.BookingRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.RatingSummary;
import com.ustamnerede.backend.repository.ReviewRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Değerlendirme: yalnızca randevunun müşterisi, randevu tamamlandıysa ve bir kez yapabilir. */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final ProviderProfileRepository providerRepository;
    private final CurrentUserService currentUserService;
    private final ContentModerator contentModerator;

    @Transactional
    public ReviewResponse create(ReviewCreateRequest request) {
        User customer = currentUserService.requireUser();
        Booking booking = bookingRepository.findDetailedById(request.bookingId())
                .orElseThrow(() -> ApiException.notFound("Randevu bulunamadı."));
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("Yalnızca kendi randevunuzu değerlendirebilirsiniz.");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw ApiException.conflict("Yalnızca tamamlanan randevular değerlendirilebilir.");
        }
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw ApiException.conflict("Bu randevuyu zaten değerlendirdiniz.");
        }
        String comment = InputNormalizer.text(request.comment());
        contentModerator.check(comment);

        // Puan ortalaması aynı anda gelen iki değerlendirmede bozulmasın diye usta satırı kilitlenir.
        ProviderProfile provider = providerRepository.findByIdForUpdate(booking.getProvider().getId())
                .orElseThrow(() -> ApiException.notFound("Usta bulunamadı."));

        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(customer);
        review.setProvider(provider);
        review.setRating(request.rating());
        review.setComment(comment);
        try {
            reviewRepository.saveAndFlush(review);
        } catch (DataIntegrityViolationException ex) {
            throw ApiException.conflict("Bu randevuyu zaten değerlendirdiniz.");
        }

        RatingSummary summary = reviewRepository.summarizeByProviderId(provider.getId());
        provider.setAverageRating(BigDecimal.valueOf(summary.average()).setScale(2, RoundingMode.HALF_UP));
        provider.setReviewCount(summary.count().intValue());
        return DtoMapper.toReview(review);
    }
}
