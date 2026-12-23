package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.ProviderApplicationRequest;
import com.ustamnerede.backend.dto.response.AdminApplicationResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.ProviderApplicationResponse;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderApplication;
import com.ustamnerede.backend.entity.ProviderDocument;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.enums.ApplicationStatus;
import com.ustamnerede.backend.entity.enums.DocumentType;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.CategoryRepository;
import com.ustamnerede.backend.repository.ProviderApplicationRepository;
import com.ustamnerede.backend.repository.ProviderDocumentRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderApplicationService {

    private static final int MAX_DOCUMENT_BYTES = 900 * 1024;

    private final ProviderApplicationRepository applicationRepository;
    private final ProviderDocumentRepository documentRepository;
    private final ProviderProfileRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;
    private final Clock clock;

    @Transactional(readOnly = true)
    public ProviderApplicationResponse getMine() {
        return toResponse(currentUserService.requireProviderProfile());
    }

    @Transactional
    public ProviderApplicationResponse submit(ProviderApplicationRequest request) {
        ProviderProfile profile = requireEditableProfile();
        if (!documentRepository.existsByProviderIdAndType(profile.getId(), DocumentType.MASTERY_CERTIFICATE)) {
            throw ApiException.badRequest("Ustalık belgenizi yükleyin.");
        }
        List<Category> categories = categoryRepository.findAllById(request.categoryIds());
        if (categories.size() != request.categoryIds().size() || categories.stream().anyMatch(c -> !c.isActive())) {
            throw ApiException.badRequest("categoryIds", "Seçilen hizmetlerden biri bulunamadı veya artık kullanılmıyor.");
        }
        profile.setCategories(new HashSet<>(categories));
        profile.setExperienceYears(request.experienceYears());

        ProviderApplication application = applicationRepository.findById(profile.getId()).orElseGet(ProviderApplication::new);
        application.setProvider(profile);
        application.setBusinessName(request.businessName().trim());
        application.setBusinessAddress(request.businessAddress().trim());
        application.setTaxNumber(request.taxNumber());
        application.setReviewNote(null);
        application.setSubmittedAt(LocalDateTime.now(clock));
        applicationRepository.saveAndFlush(application);
        return toResponse(profile);
    }

    @Transactional
    public ProviderApplicationResponse uploadDocument(DocumentType type, byte[] data) {
        ProviderProfile profile = requireEditableProfile();
        if (data.length > MAX_DOCUMENT_BYTES) {
            throw ApiException.badRequest("Belge en fazla 900 KB olabilir.");
        }
        ProviderDocument document = documentRepository.findByProviderIdAndType(profile.getId(), type)
                .orElseGet(ProviderDocument::new);
        document.setProviderId(profile.getId());
        document.setType(type);
        document.setContentType(detectContentType(data));
        document.setData(data);
        document.setUploadedAt(LocalDateTime.now(clock));
        documentRepository.saveAndFlush(document);
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminApplicationResponse> pending(int page, int size) {
        return PageResponse.of(applicationRepository.findPending(Paging.of(page, size, Sort.by("submittedAt"))),
                application -> toAdminResponse(application.getProvider()));
    }

    @Transactional(readOnly = true)
    public AdminApplicationResponse get(Long providerId) {
        return toAdminResponse(providerRepository.findById(providerId)
                .orElseThrow(() -> ApiException.notFound("Usta bulunamadı.")));
    }

    @Transactional(readOnly = true)
    public ProviderDocument document(Long providerId, DocumentType type) {
        return documentRepository.findByProviderIdAndType(providerId, type)
                .orElseThrow(() -> ApiException.notFound("Belge bulunamadı."));
    }

    @Transactional
    public AdminApplicationResponse reject(Long providerId, String reason) {
        ProviderApplication application = applicationRepository.findById(providerId)
                .orElseThrow(() -> ApiException.notFound("Bu ustanın başvurusu yok."));
        application.setReviewNote(reason.trim());
        application.getProvider().setApproved(false);
        return toAdminResponse(application.getProvider());
    }

    private ProviderProfile requireEditableProfile() {
        ProviderProfile profile = currentUserService.requireProviderProfile();
        if (profile.isApproved()) {
            throw ApiException.conflict("Hesabınız onaylı; başvuru bilgileri artık değiştirilemez.");
        }
        return profile;
    }

    private AdminApplicationResponse toAdminResponse(ProviderProfile profile) {
        return new AdminApplicationResponse(DtoMapper.toAdminProvider(profile), toResponse(profile));
    }

    private ProviderApplicationResponse toResponse(ProviderProfile profile) {
        ProviderApplication application = applicationRepository.findById(profile.getId()).orElse(null);
        var documents = documentRepository.findSummaries(profile.getId());
        if (application == null) {
            return new ProviderApplicationResponse(
                    profile.isApproved() ? ApplicationStatus.APPROVED : ApplicationStatus.NOT_SUBMITTED,
                    null, null, null, null, null, documents);
        }
        ApplicationStatus status = profile.isApproved() ? ApplicationStatus.APPROVED
                : application.getReviewNote() != null ? ApplicationStatus.REJECTED : ApplicationStatus.PENDING;
        return new ProviderApplicationResponse(status, application.getBusinessName(), application.getBusinessAddress(),
                application.getTaxNumber(), application.getReviewNote(), application.getSubmittedAt(), documents);
    }

    private static String detectContentType(byte[] data) {
        String start = new String(data, 0, Math.min(data.length, 8), StandardCharsets.ISO_8859_1);
        if (start.startsWith("%PDF-")) {
            return "application/pdf";
        }
        if (start.startsWith("\u00FF\u00D8\u00FF")) {
            return "image/jpeg";
        }
        if (start.startsWith("\u0089PNG")) {
            return "image/png";
        }
        throw ApiException.badRequest("Belge PDF, JPG veya PNG olmalı.");
    }
}
