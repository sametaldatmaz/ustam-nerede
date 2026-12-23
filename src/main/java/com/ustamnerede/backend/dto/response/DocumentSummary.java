package com.ustamnerede.backend.dto.response;

import com.ustamnerede.backend.entity.enums.DocumentType;

import java.time.LocalDateTime;

public record DocumentSummary(DocumentType type, String contentType, LocalDateTime uploadedAt) {
}
