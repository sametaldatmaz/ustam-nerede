package com.ustamnerede.backend.repository;

import org.springframework.data.jpa.repository.Query;
import com.ustamnerede.backend.entity.Kategori;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KategoriRepository extends JpaRepository<Kategori, Long> {

    @Query("select k from Kategori k where k.active = true order by k.name")
    List<Kategori> kategoriler();

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
