package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ProviderApplicationResponse(
        ApplicationStatus status,
        String businessName,
        String businessAddress,
        String taxNumber,
        String reviewNote,
        LocalDateTime submittedAt,
        List<DocumentSummary> documents) {
}
