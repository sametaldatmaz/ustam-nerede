package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.ProviderProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {

    @EntityGraph(attributePaths = {"user", "categories"})
    Optional<ProviderProfile> findByUserId(Long userId);

    /**
     * Herkese açık usta listesi: yalnızca admin onaylı ve hesabı aktif ustalar.
     * categoryId ve city isteğe bağlı filtrelerdir (null = filtre yok).
     */
    @EntityGraph(attributePaths = "user")
    @Query("""
            select p from ProviderProfile p
            where p.approved = true
              and p.user.enabled = true
              and (:city is null or p.city = :city)
              and (:categoryId is null or exists (
                    select 1 from p.categories c
                    where c.id = :categoryId and c.active = true))
            """)
    Page<ProviderProfile> searchListed(@Param("categoryId") Long categoryId,
                                       @Param("city") String city,
                                       Pageable pageable);

    /** Herkese açık profil detayı; onaysız veya kapatılmış usta bulunamaz. */
    @EntityGraph(attributePaths = {"user", "categories"})
    @Query("""
            select p from ProviderProfile p
            where p.id = :id and p.approved = true and p.user.enabled = true
            """)
    Optional<ProviderProfile> findListedById(@Param("id") Long id);

    /**
     * Satır kilidi (SELECT ... FOR UPDATE). Aynı ustaya eşzamanlı randevu
     * oluşturma/onaylama işlemlerini sıraya sokarak çakışmayı önler.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProviderProfile p where p.id = :id")
    Optional<ProviderProfile> findByIdForUpdate(@Param("id") Long id);

    /** Yönetici: tüm ustalar veya onay durumuna göre filtreli. */
    @EntityGraph(attributePaths = "user")
    @Query("select p from ProviderProfile p where (:approved is null or p.approved = :approved)")
    Page<ProviderProfile> findAllForAdmin(@Param("approved") Boolean approved, Pageable pageable);

    long countByApprovedFalse();
}
