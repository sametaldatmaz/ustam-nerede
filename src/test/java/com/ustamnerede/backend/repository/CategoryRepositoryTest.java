package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Kategori;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategoryRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private KategoriRepository kategoriRepository;

    @Test
    void softDeletedCategoryIsHiddenButKept() {
        Kategori plumbing = persistCategory("Test Tesisat");
        Kategori deleted = persistCategory("Test Silinen");
        deleted.setActive(false);
        em.flush();

        assertThat(kategoriRepository.findAllByActiveTrueOrderByNameAsc())
                .contains(plumbing)
                .doesNotContain(deleted);
        assertThat(kategoriRepository.findByIdAndActiveTrue(deleted.getId())).isEmpty();
        assertThat(kategoriRepository.findById(deleted.getId())).isPresent();
    }

    @Test
    void checksNameUniquenessIgnoringCaseWithTurkishLetters() {
        Kategori electric = persistCategory("Test Elektrik");
        Kategori construction = persistCategory("Test İnşaat");
        em.flush();

        assertThat(kategoriRepository.existsByName("test elektrik")).isTrue();
        assertThat(kategoriRepository.existsByName("TEST ELEKTRİK")).isTrue();
        assertThat(kategoriRepository.existsByName("test inşaat")).isTrue();
        assertThat(kategoriRepository.existsByName("Test Boya")).isFalse();
        assertThat(kategoriRepository.existsByNameAndIdNot("Test Elektrik", electric.getId())).isFalse();
        assertThat(kategoriRepository.existsByNameAndIdNot("Test Elektrik", construction.getId())).isTrue();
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
