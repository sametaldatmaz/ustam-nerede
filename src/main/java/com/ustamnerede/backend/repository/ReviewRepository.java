package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBookingId(Long bookingId);

    @EntityGraph(attributePaths = "customer")
    Page<Review> findAllByProviderId(Long providerId, Pageable pageable);

    /** Ustanın ortalama puanı ve değerlendirme sayısı (profil özetini güncellemek için). */
    @Query("""
            select new com.ustamnerede.backend.repository.RatingSummary(
                coalesce(avg(r.rating), 0.0), count(r))
            from Review r
            where r.provider.id = :providerId
            """)
    RatingSummary summarizeByProviderId(@Param("providerId") Long providerId);

    /** Verilen randevulardan hangilerinin değerlendirildiği ("Değerlendir" butonunu göstermek için). */
    @Query("select r.booking.id from Review r where r.booking.id in :bookingIds")
    Set<Long> findReviewedBookingIds(@Param("bookingIds") Collection<Long> bookingIds);
}
