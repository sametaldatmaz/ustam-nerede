package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.UstaBasvurusu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UstaBasvuruRepository extends JpaRepository<UstaBasvurusu, Long> {

    @EntityGraph(attributePaths = {"provider", "provider.user"})
    @Query("""
            select a from UstaBasvurusu a
            where a.provider.approved = false
              and a.provider.user.enabled = true
              and a.reviewNote is null
            """)
    Page<UstaBasvurusu> bekleyenleriGetir(Pageable pageable);
}
