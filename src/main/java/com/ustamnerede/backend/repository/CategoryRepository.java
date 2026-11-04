package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByActiveTrueOrderByNameAsc();

    Optional<Category> findByIdAndActiveTrue(Long id);

    // IgnoreCase kullanılmaz: SQL'de upper() Türkçe İ/I'yı bozar. name sütunu
    // utf8mb4_turkish_ci olduğundan '=' karşılaştırması zaten büyük/küçük harf duyarsızdır.
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
