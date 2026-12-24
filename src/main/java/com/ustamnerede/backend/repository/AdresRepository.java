package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Adres;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdresRepository extends JpaRepository<Adres, Long> {

    List<Adres> findAllByUserIdAndActiveTrueOrderByDefaultAddressDescCreatedAtDesc(Long kullaniciId);

    Optional<Adres> findByIdAndUserIdAndActiveTrue(Long id, Long kullaniciId);

    Optional<Adres> findFirstByUserIdAndCityAndDistrictAndAddressLineAndActiveTrue(
            Long kullaniciId, String il, String ilce, String addressLine);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Adres a set a.defaultAddress = false where a.user.id = :userId and a.defaultAddress = true")
    int varsayilanAdresiKaldir(@Param("userId") Long kullaniciId);

    List<Adres> findAllByUserId(Long kullaniciId);
}
