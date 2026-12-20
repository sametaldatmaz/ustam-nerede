package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUserIdAndActiveTrueOrderByDefaultAddressDescCreatedAtDesc(Long userId);

    /** Sahiplik kontrolü: başka kullanıcının veya silinmiş adres bulunamaz. */
    Optional<Address> findByIdAndUserIdAndActiveTrue(Long id, Long userId);

    /** Randevuda girilen adres kullanıcının kayıtlı adreslerinde zaten varsa yeniden kullanılır. */
    Optional<Address> findFirstByUserIdAndCityAndDistrictAndAddressLineAndActiveTrue(
            Long userId, String city, String district, String addressLine);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Address a set a.defaultAddress = false where a.user.id = :userId and a.defaultAddress = true")
    int clearDefaultForUser(@Param("userId") Long userId);

    /** Hesap silme: kullanıcının pasif olanlar dahil tüm adresleri. */
    List<Address> findAllByUserId(Long userId);
}
