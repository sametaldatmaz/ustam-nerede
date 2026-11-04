package com.ustamnerede.backend.dto.response;

public record CategoryResponse(Long id, String name, String description, String iconUrl, boolean active) {
}
