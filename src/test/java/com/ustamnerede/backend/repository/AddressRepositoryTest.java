package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Address;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class AddressRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private AddressRepository addressRepository;

    @Test
    void ownerLookupHidesOtherUsersAndDeletedAddresses() {
        User owner = persistUser(Role.CUSTOMER);
        User stranger = persistUser(Role.CUSTOMER);
        Address active = persistAddress(owner);
        Address deleted = persistAddress(owner);
        deleted.setActive(false);
        em.flush();

        assertThat(addressRepository.findByIdAndUserIdAndActiveTrue(active.getId(), owner.getId())).isPresent();
        assertThat(addressRepository.findByIdAndUserIdAndActiveTrue(active.getId(), stranger.getId())).isEmpty();
        assertThat(addressRepository.findByIdAndUserIdAndActiveTrue(deleted.getId(), owner.getId())).isEmpty();
        assertThat(addressRepository.findAllByUserIdAndActiveTrueOrderByDefaultAddressDescCreatedAtDesc(owner.getId()))
                .containsExactly(active);
    }

    @Test
    void clearsDefaultFlagOnlyForGivenUser() {
        User owner = persistUser(Role.CUSTOMER);
        User other = persistUser(Role.CUSTOMER);
        Address ownerDefault = persistAddress(owner);
        ownerDefault.setDefaultAddress(true);
        Address otherDefault = persistAddress(other);
        otherDefault.setDefaultAddress(true);
        em.flush();

        assertThat(addressRepository.clearDefaultForUser(owner.getId())).isEqualTo(1);

        assertThat(em.find(Address.class, ownerDefault.getId()).isDefaultAddress()).isFalse();
        assertThat(em.find(Address.class, otherDefault.getId()).isDefaultAddress()).isTrue();
    }
}
