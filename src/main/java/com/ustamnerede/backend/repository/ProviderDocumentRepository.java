package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.dto.response.DocumentSummary;
import com.ustamnerede.backend.entity.ProviderDocument;
import com.ustamnerede.backend.entity.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProviderDocumentRepository extends JpaRepository<ProviderDocument, Long> {

    Optional<ProviderDocument> findByProviderIdAndType(Long providerId, DocumentType type);

    boolean existsByProviderIdAndType(Long providerId, DocumentType type);

    void deleteAllByProviderId(Long providerId);

    @Query("""
            select new com.ustamnerede.backend.dto.response.DocumentSummary(d.type, d.contentType, d.uploadedAt)
            from ProviderDocument d
            where d.providerId = :providerId
            order by d.id
            """)
    List<DocumentSummary> findSummaries(@Param("providerId") Long providerId);
}
