package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class AddressRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private AdresRepository adresRepository;

    @Test
    void ownerLookupHidesOtherUsersAndDeletedAddresses() {
        Kullanici owner = persistUser(Rol.CUSTOMER);
        Kullanici stranger = persistUser(Rol.CUSTOMER);
        Adres active = persistAddress(owner);
        Adres deleted = persistAddress(owner);
        deleted.setActive(false);
        em.flush();

        assertThat(adresRepository.findByIdAndUserIdAndActiveTrue(active.getId(), owner.getId())).isPresent();
        assertThat(adresRepository.findByIdAndUserIdAndActiveTrue(active.getId(), stranger.getId())).isEmpty();
        assertThat(adresRepository.findByIdAndUserIdAndActiveTrue(deleted.getId(), owner.getId())).isEmpty();
        assertThat(adresRepository.findAllByUserIdAndActiveTrueOrderByDefaultAddressDescCreatedAtDesc(owner.getId()))
                .containsExactly(active);
    }

    @Test
    void clearsDefaultFlagOnlyForGivenUser() {
        Kullanici owner = persistUser(Rol.CUSTOMER);
        Kullanici other = persistUser(Rol.CUSTOMER);
        Adres ownerDefault = persistAddress(owner);
        ownerDefault.setDefaultAddress(true);
        Adres otherDefault = persistAddress(other);
        otherDefault.setDefaultAddress(true);
        em.flush();

        assertThat(adresRepository.varsayilanAdresiKaldir(owner.getId())).isEqualTo(1);

        assertThat(em.find(Adres.class, ownerDefault.getId()).isDefaultAddress()).isFalse();
        assertThat(em.find(Adres.class, otherDefault.getId()).isDefaultAddress()).isTrue();
    }
}
