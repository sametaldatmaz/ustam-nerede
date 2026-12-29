package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.UstaBasvurusu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UstaBasvuruRepository extends JpaRepository<UstaBasvurusu, Long> {

    @EntityGraph(attributePaths = {"provider", "provider.user"})
    @Query("""
            select a from UstaBasvurusu a
            where a.provider.approved = false
              and a.provider.user.enabled = true
              and a.reviewNote is null
            order by a.submittedAt
            """)
    List<UstaBasvurusu> yeniUstaBasvurulari();
}
