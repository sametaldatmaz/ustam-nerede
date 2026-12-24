package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private KullaniciRepository kullaniciRepository;

    @Test
    void findsUserByEmail() {
        Kullanici kullanici = persistUser(Rol.CUSTOMER);
        em.flush();

        assertThat(kullaniciRepository.findByEmail(kullanici.getEmail())).contains(kullanici);
        assertThat(kullaniciRepository.existsByEmail(kullanici.getEmail())).isTrue();
        assertThat(kullaniciRepository.existsByEmail("yok@test.local")).isFalse();
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() {
        Kullanici first = persistUser(Rol.CUSTOMER);
        em.flush();

        Kullanici duplicate = persistUser(Rol.CUSTOMER);
        duplicate.setEmail(first.getEmail().toUpperCase());

        assertThatThrownBy(() -> em.flush()).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsDuplicateEmailWithDottedAndDotlessI() {
        Kullanici first = persistUser(Rol.CUSTOMER);
        first.setEmail("ali.yilmaz@test.local");
        em.flush();

        assertThat(kullaniciRepository.existsByEmail("ALI.YILMAZ@TEST.LOCAL")).isTrue();
        assertThatThrownBy(() -> {
            Kullanici duplicate = persistUser(Rol.CUSTOMER);
            duplicate.setEmail("ALI.YILMAZ@TEST.LOCAL");
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsUnknownRoleAtDatabaseLevel() {
        Kullanici kullanici = persistUser(Rol.CUSTOMER);
        em.flush();

        assertThatThrownBy(() -> em.getEntityManager()
                .createNativeQuery("update kullanicilar set role = 'SUPERUSER' where id = :id")
                .setParameter("id", kullanici.getId())
                .executeUpdate())
                .isInstanceOf(PersistenceException.class);
    }
}
