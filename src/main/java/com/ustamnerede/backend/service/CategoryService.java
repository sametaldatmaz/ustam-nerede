package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.CategoryRequest;
import com.ustamnerede.backend.dto.response.CategoryResponse;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.exception.ApiException;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> listActive() {
        return categoryRepository.findAllByActiveTrueOrderByNameAsc().stream().map(DtoMapper::toCategory).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getActive(Long id) {
        return categoryRepository.findByIdAndActiveTrue(id).map(DtoMapper::toCategory)
                .orElseThrow(() -> ApiException.notFound("Kategori bulunamadı."));
    }

    /** Yönetici: pasif (silinmiş) kategoriler dahil. */
    @Transactional(readOnly = true)
    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll(Sort.by("name")).stream().map(DtoMapper::toCategory).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByName(name)) {
            throw ApiException.conflict("name", "Bu isimde bir kategori zaten var.");
        }
        Category category = new Category();
        apply(category, request, name);
        return DtoMapper.toCategory(categoryRepository.saveAndFlush(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Kategori bulunamadı."));
        String name = request.name().trim();
        if (categoryRepository.existsByNameAndIdNot(name, id)) {
            throw ApiException.conflict("name", "Bu isimde bir kategori zaten var.");
        }
        apply(category, request, name);
        return DtoMapper.toCategory(category);
    }

    /** Soft delete: geçmiş randevular ve usta ilişkileri bozulmasın diye kayıt pasifleştirilir. */
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Kategori bulunamadı."));
        category.setActive(false);
    }

    private static void apply(Category category, CategoryRequest request, String name) {
        category.setName(name);
        category.setDescription(InputNormalizer.text(request.description()));
        category.setIconUrl(InputNormalizer.text(request.iconUrl()));
        if (request.active() != null) {
            category.setActive(request.active());
        }
    }
}
