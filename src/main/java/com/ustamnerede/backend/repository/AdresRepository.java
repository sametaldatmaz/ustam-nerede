package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Adres;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdresRepository extends JpaRepository<Adres, Long> {

    Optional<Adres> findFirstByUserIdAndCityAndDistrictAndAddressLineAndActiveTrue(
            Long kullaniciId, String il, String ilce, String addressLine);

    List<Adres> findAllByUserId(Long kullaniciId);
}
