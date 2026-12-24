package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Odeme;
import com.ustamnerede.backend.entity.enums.OdemeKayitDurumu;
import com.ustamnerede.backend.entity.enums.OdemeTuru;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OdemeRepository extends JpaRepository<Odeme, Long> {

    @EntityGraph(attributePaths = {"booking"})
    Optional<Odeme> findByConversationId(String conversationId);

    Optional<Odeme> findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(Long randevuId, OdemeTuru tur, OdemeKayitDurumu durum);

    List<Odeme> findAllByBookingIdOrderByIdAsc(Long randevuId);
}
