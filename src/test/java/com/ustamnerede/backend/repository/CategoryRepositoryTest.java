package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Category;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategoryRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void softDeletedCategoryIsHiddenButKept() {
        Category plumbing = persistCategory("Test Tesisat");
        Category deleted = persistCategory("Test Silinen");
        deleted.setActive(false);
        em.flush();

        assertThat(categoryRepository.findAllByActiveTrueOrderByNameAsc())
                .contains(plumbing)
                .doesNotContain(deleted);
        assertThat(categoryRepository.findByIdAndActiveTrue(deleted.getId())).isEmpty();
        assertThat(categoryRepository.findById(deleted.getId())).isPresent();
    }

    @Test
    void checksNameUniquenessIgnoringCaseWithTurkishLetters() {
        Category electric = persistCategory("Test Elektrik");
        Category construction = persistCategory("Test İnşaat");
        em.flush();

        assertThat(categoryRepository.existsByName("test elektrik")).isTrue();
        assertThat(categoryRepository.existsByName("TEST ELEKTRİK")).isTrue();
        assertThat(categoryRepository.existsByName("test inşaat")).isTrue();
        assertThat(categoryRepository.existsByName("Test Boya")).isFalse();
        assertThat(categoryRepository.existsByNameAndIdNot("Test Elektrik", electric.getId())).isFalse();
        assertThat(categoryRepository.existsByNameAndIdNot("Test Elektrik", construction.getId())).isTrue();
    }

    @Test
    void rejectsDuplicateNameDifferingOnlyInCase() {
        persistCategory("Test İnşaat");
        em.flush();

        assertThatThrownBy(() -> {
            persistCategory("test inşaat");
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }
}
