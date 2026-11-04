package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.ProviderProfileUpdateRequest;
import com.ustamnerede.backend.dto.response.MyProviderProfileResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.ProviderResponse;
import com.ustamnerede.backend.dto.response.ReviewResponse;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.CategoryRepository;
import com.ustamnerede.backend.repository.ProviderProfileRepository;
import com.ustamnerede.backend.repository.ReviewRepository;
import com.ustamnerede.backend.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderService {

    /** Herkese açık listede en yüksek puanlı ustalar önce gelir. */
    private static final Sort LISTING_SORT = Sort.by(Sort.Order.desc("averageRating"), Sort.Order.desc("reviewCount"),
            Sort.Order.asc("id"));

    private final ProviderProfileRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public PageResponse<ProviderResponse> search(Long categoryId, String city, int page, int size) {
        return PageResponse.of(
                providerRepository.searchListed(categoryId, InputNormalizer.text(city), Paging.of(page, size, LISTING_SORT)),
                DtoMapper::toProvider);
    }

    @Transactional(readOnly = true)
    public ProviderResponse getListed(Long id) {
        return DtoMapper.toProvider(findListed(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> reviews(Long providerId, int page, int size) {
        findListed(providerId);
        return PageResponse.of(
                reviewRepository.findAllByProviderId(providerId, Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                DtoMapper::toReview);
    }

    @Transactional(readOnly = true)
    public MyProviderProfileResponse getMine() {
        ProviderProfile profile = currentUserService.requireProviderProfile();
        return new MyProviderProfileResponse(DtoMapper.toProvider(profile), profile.isApproved());
    }

    @Transactional
    public MyProviderProfileResponse updateMine(ProviderProfileUpdateRequest request) {
        ProviderProfile profile = currentUserService.requireProviderProfile();

        List<Category> categories = categoryRepository.findAllById(request.categoryIds());
        if (categories.size() != request.categoryIds().size() || categories.stream().anyMatch(c -> !c.isActive())) {
            throw ApiException.badRequest("categoryIds", "Seçilen kategorilerden biri bulunamadı veya artık kullanılmıyor.");
        }

        profile.setHeadline(InputNormalizer.text(request.headline()));
        profile.setPhotoUrl(validatePhotoUrl(request.photoUrl()));
        profile.setBio(InputNormalizer.text(request.bio()));
        profile.setExperienceYears(request.experienceYears());
        profile.setCity(request.city().trim());
        profile.setDistrict(InputNormalizer.text(request.district()));
        profile.setAvailable(request.available());
        profile.setCategories(new HashSet<>(categories));
        return new MyProviderProfileResponse(DtoMapper.toProvider(profile), profile.isApproved());
    }

    private ProviderProfile findListed(Long id) {
        return providerRepository.findListedById(id).orElseThrow(() -> ApiException.notFound("Usta bulunamadı."));
    }

    /** Yalnızca https adresleri kabul edilir (karışık içerik ve javascript: gibi şemalar engellenir). */
    private static String validatePhotoUrl(String value) {
        String url = InputNormalizer.text(value);
        if (url == null) {
            return null;
        }
        try {
            URI uri = URI.create(url);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null) {
                return url;
            }
        } catch (IllegalArgumentException ignored) {
            // Aşağıdaki hata mesajı döner.
        }
        throw ApiException.badRequest("photoUrl", "Fotoğraf adresi https:// ile başlayan geçerli bir bağlantı olmalı.");
    }
}
