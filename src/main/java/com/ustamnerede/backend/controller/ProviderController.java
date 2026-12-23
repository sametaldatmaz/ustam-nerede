package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.ProviderApplicationRequest;
import com.ustamnerede.backend.dto.request.ProviderProfileUpdateRequest;
import com.ustamnerede.backend.dto.response.MyProviderProfileResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.ProviderApplicationResponse;
import com.ustamnerede.backend.dto.response.ProviderResponse;
import com.ustamnerede.backend.dto.response.ReviewResponse;
import com.ustamnerede.backend.entity.enums.DocumentType;
import com.ustamnerede.backend.service.ProviderApplicationService;
import com.ustamnerede.backend.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;
    private final ProviderApplicationService applicationService;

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

    @PutMapping("/me/photo")
    @PreAuthorize("hasRole('PROVIDER')")
    public MyProviderProfileResponse updatePhoto(@RequestBody byte[] data) {
        return providerService.updatePhoto(data);
    }

    @DeleteMapping("/me/photo")
    @PreAuthorize("hasRole('PROVIDER')")
    public MyProviderProfileResponse deletePhoto() {
        return providerService.deletePhoto();
    }

    @GetMapping("/me/application")
    @PreAuthorize("hasRole('PROVIDER')")
    public ProviderApplicationResponse application() {
        return applicationService.getMine();
    }

    @PutMapping("/me/application")
    @PreAuthorize("hasRole('PROVIDER')")
    public ProviderApplicationResponse submitApplication(@Valid @RequestBody ProviderApplicationRequest request) {
        return applicationService.submit(request);
    }

    @PutMapping("/me/documents/{type}")
    @PreAuthorize("hasRole('PROVIDER')")
    public ProviderApplicationResponse uploadDocument(@PathVariable DocumentType type, @RequestBody byte[] data) {
        return applicationService.uploadDocument(type, data);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
                .body(providerService.photo(id));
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
