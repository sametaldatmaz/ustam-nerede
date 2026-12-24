package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Usta;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UstaRepository extends JpaRepository<Usta, Long> {

    @EntityGraph(attributePaths = {"user", "categories"})
    Optional<Usta> findByUserId(Long kullaniciId);

    @EntityGraph(attributePaths = "user")
    @Query("""
            select p from Usta p
            where p.approved = true
              and p.user.enabled = true
              and (:city is null or p.city = :city)
              and (:categoryId is null or exists (
                    select 1 from p.categories c
                    where c.id = :categoryId and c.active = true))
            """)
    Page<Usta> ustaAra(@Param("categoryId") Long kategoriId,
                                       @Param("city") String il,
                                       Pageable pageable);

    @EntityGraph(attributePaths = {"user", "categories"})
    @Query("""
            select p from Usta p
            where p.id = :id and p.approved = true and p.user.enabled = true
            """)
    Optional<Usta> onayliUstaGetir(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Usta p where p.id = :id")
    Optional<Usta> kilitleyerekGetir(@Param("id") Long id);

    @EntityGraph(attributePaths = "user")
    @Query("select p from Usta p where (:approved is null or p.approved = :approved)")
    Page<Usta> adminIcinListele(@Param("approved") Boolean onayli, Pageable pageable);

    long countByApprovedFalse();
}
