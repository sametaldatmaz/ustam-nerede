package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.OdemeDurumu;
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

public interface RandevuRepository extends JpaRepository<Randevu, Long> {

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where b.id = :id")
    Optional<Randevu> randevuGetir(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where b.customer.id = :musteriId")
    Page<Randevu> randevularim(@Param("musteriId") Long musteriId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where b.provider.id = :ustaId and (:durum is null or b.status = :durum)")
    Page<Randevu> ustaRandevulari(@Param("ustaId") Long ustaId, @Param("durum") RandevuDurumu durum, Pageable pageable);

    @Query("""
            select count(b) > 0 from Randevu b
            where b.provider.id = :providerId
              and b.status in :statuses
              and b.scheduledAt > :from
              and b.scheduledAt < :to
              and (:excludeId is null or b.id <> :excludeId)
            """)
    boolean cakismaVarMi(@Param("providerId") Long ustaId,
                           @Param("statuses") Collection<RandevuDurumu> durumlar,
                           @Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to,
                           @Param("excludeId") Long haricId);

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where (:status is null or b.status = :status)")
    Page<Randevu> randevular(@Param("status") RandevuDurumu durum, Pageable pageable);

    @Query("select new com.ustamnerede.backend.repository.DurumSayisi(b.status, count(b)) from Randevu b group by b.status")
    List<DurumSayisi> durumaGoreSay();

    List<Randevu> findAllByCustomerId(Long musteriId);

    List<Randevu> findAllByProviderIdAndStatusIn(Long ustaId, Collection<RandevuDurumu> durumlar);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where b.id = :id")
    Optional<Randevu> kilitleyerekGetir(@Param("id") Long id);

    @Query("select b.id from Randevu b where b.paymentStatus = :status and b.chargeDueAt <= :now")
    List<Long> suresiDolanlariBul(@Param("status") OdemeDurumu durum, @Param("now") LocalDateTime simdi);

    boolean existsByCustomerIdAndPaymentStatus(Long musteriId, OdemeDurumu durum);

    @EntityGraph(attributePaths = {"customer", "provider", "provider.user", "category"})
    @Query("select b from Randevu b where b.paymentStatus in :durumlar")
    Page<Randevu> odemeSorunlari(@Param("durumlar") Collection<OdemeDurumu> durumlar, Pageable pageable);
}
