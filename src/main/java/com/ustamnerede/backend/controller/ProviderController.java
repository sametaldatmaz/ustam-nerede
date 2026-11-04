package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.ProviderProfileUpdateRequest;
import com.ustamnerede.backend.dto.response.MyProviderProfileResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.ProviderResponse;
import com.ustamnerede.backend.dto.response.ReviewResponse;
import com.ustamnerede.backend.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    /** Herkese açık usta listesi; yalnızca onaylı ve aktif ustalar. */
    @GetMapping
    public PageResponse<ProviderResponse> search(@RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String city,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "12") int size) {
        return providerService.search(categoryId, city, page, size);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PROVIDER')")
    public MyProviderProfileResponse getMine() {
        return providerService.getMine();
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PROVIDER')")
    public MyProviderProfileResponse updateMine(@Valid @RequestBody ProviderProfileUpdateRequest request) {
        return providerService.updateMine(request);
    }

    @GetMapping("/{id}")
    public ProviderResponse get(@PathVariable Long id) {
        return providerService.getListed(id);
    }

    @GetMapping("/{id}/reviews")
    public PageResponse<ReviewResponse> reviews(@PathVariable Long id,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return providerService.reviews(id, page, size);
    }
}
