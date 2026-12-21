package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findDetailedById(@Param("id") Long id);

    /** Müşterinin kendi randevuları. */
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    Page<Booking> findAllByCustomerId(Long customerId, Pageable pageable);

    /** Ustaya gelen randevular. */
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    Page<Booking> findAllByProviderId(Long providerId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    Page<Booking> findAllByProviderIdAndStatus(Long providerId, BookingStatus status, Pageable pageable);

    /**
     * Çakışma kontrolü: ustanın (from, to) aralığında aktif randevusu var mı?
     * excludeId, durum güncellenen randevunun kendisini hariç tutmak içindir (null olabilir).
     */
    @Query("""
            select count(b) > 0 from Booking b
            where b.provider.id = :providerId
              and b.status in :statuses
              and b.scheduledAt > :from
              and b.scheduledAt < :to
              and (:excludeId is null or b.id <> :excludeId)
            """)
    boolean existsConflict(@Param("providerId") Long providerId,
                           @Param("statuses") Collection<BookingStatus> statuses,
                           @Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to,
                           @Param("excludeId") Long excludeId);

    /** Yönetici: tüm randevular veya duruma göre filtreli. */
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Booking b where (:status is null or b.status = :status)")
    Page<Booking> findAllForAdmin(@Param("status") BookingStatus status, Pageable pageable);

    @Query("select new com.ustamnerede.backend.repository.StatusCount(b.status, count(b)) from Booking b group by b.status")
    List<StatusCount> countByStatus();

    /** Hesap silme: müşterinin tüm randevuları (adres anlık görüntüsünü anonimleştirmek için). */
    List<Booking> findAllByCustomerId(Long customerId);

    /** Hesap silme: ustanın hâlâ aktif (bekleyen/onaylı) randevuları. */
    List<Booking> findAllByProviderIdAndStatusIn(Long providerId, Collection<BookingStatus> statuses);

    /** Ödeme işlemleri için satır kilidiyle okuma: aynı randevudan iki kez tahsilat yapılmasını engeller. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findDetailedByIdForUpdate(@Param("id") Long id);

    /** Onay süresi dolmuş, kalan tutarı otomatik çekilecek randevular. */
    @Query("select b.id from Booking b where b.paymentStatus = :status and b.chargeDueAt <= :now")
    List<Long> findIdsDueForCharge(@Param("status") PaymentStatus status, @Param("now") LocalDateTime now);

    /** Müşterinin ödenmemiş (karttan çekilememiş) borcu var mı? */
    boolean existsByCustomerIdAndPaymentStatus(Long customerId, PaymentStatus status);

    /** Yönetici: itiraz edilen ve tahsil edilemeyen ödemeler. */
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    Page<Booking> findAllByPaymentStatusIn(Collection<PaymentStatus> statuses, Pageable pageable);
}
