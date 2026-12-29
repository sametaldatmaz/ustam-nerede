package com.ustamnerede.backend.repository;

import org.springframework.data.jpa.repository.Query;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    Optional<Kullanici> findByEmail(String eposta);

    boolean existsByEmail(String eposta);

    boolean existsByPhone(String telefon);

    @Query("select k from Kullanici k order by k.createdAt desc")
    List<Kullanici> kullanicilar();

    long countByRole(Rol role);
}
