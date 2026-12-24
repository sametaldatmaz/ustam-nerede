package com.ustamnerede.backend.repository;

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

    Page<Kullanici> findAllByRole(Rol role, Pageable pageable);

    long countByRole(Rol role);
}
