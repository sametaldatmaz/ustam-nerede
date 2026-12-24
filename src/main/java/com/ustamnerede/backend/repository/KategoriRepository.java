package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Kategori;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KategoriRepository extends JpaRepository<Kategori, Long> {

    List<Kategori> findAllByActiveTrueOrderByNameAsc();

    Optional<Kategori> findByIdAndActiveTrue(Long id);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
