package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.dto.response.BelgeOzeti;
import com.ustamnerede.backend.entity.UstaBelgesi;
import com.ustamnerede.backend.entity.enums.BelgeTuru;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UstaBelgeRepository extends JpaRepository<UstaBelgesi, Long> {

    @Query("select b from UstaBelgesi b where b.providerId = :ustaId and b.type = :tur")
    Optional<UstaBelgesi> belgeGetir(@Param("ustaId") Long ustaId, @Param("tur") BelgeTuru tur);

    boolean existsByProviderIdAndType(Long ustaId, BelgeTuru tur);

    void deleteAllByProviderId(Long ustaId);

    @Query("""
            select new com.ustamnerede.backend.dto.response.BelgeOzeti(d.type, d.contentType, d.uploadedAt)
            from UstaBelgesi d
            where d.providerId = :providerId
            order by d.id
            """)
    List<BelgeOzeti> belgeOzetleri(@Param("providerId") Long ustaId);
}
