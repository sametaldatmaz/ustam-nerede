package com.ustamnerede.backend.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    Optional<Kullanici> findByEmail(String eposta);

    boolean existsByEmail(String eposta);

    boolean existsByPhone(String telefon);

    @Query("select k from Kullanici k where (:rol is null or k.role = :rol)")
    Page<Kullanici> kullanicilar(@Param("rol") Rol rol, Pageable pageable);

    long countByRole(Rol role);
}
