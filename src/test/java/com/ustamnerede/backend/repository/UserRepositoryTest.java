package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findsUserByEmail() {
        User user = persistUser(Role.CUSTOMER);
        em.flush();

        assertThat(userRepository.findByEmail(user.getEmail())).contains(user);
        assertThat(userRepository.existsByEmail(user.getEmail())).isTrue();
        assertThat(userRepository.existsByEmail("yok@test.local")).isFalse();
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() {
        User first = persistUser(Role.CUSTOMER);
        em.flush();

        User duplicate = persistUser(Role.CUSTOMER);
        duplicate.setEmail(first.getEmail().toUpperCase());

        assertThatThrownBy(() -> em.flush()).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsDuplicateEmailWithDottedAndDotlessI() {
        User first = persistUser(Role.CUSTOMER);
        first.setEmail("ali.yilmaz@test.local");
        em.flush();

        assertThat(userRepository.existsByEmail("ALI.YILMAZ@TEST.LOCAL")).isTrue();
        assertThatThrownBy(() -> {
            User duplicate = persistUser(Role.CUSTOMER);
            duplicate.setEmail("ALI.YILMAZ@TEST.LOCAL");
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsUnknownRoleAtDatabaseLevel() {
        User user = persistUser(Role.CUSTOMER);
        em.flush();

        assertThatThrownBy(() -> em.getEntityManager()
                .createNativeQuery("update kullanicilar set role = 'SUPERUSER' where id = :id")
                .setParameter("id", user.getId())
                .executeUpdate())
                .isInstanceOf(PersistenceException.class);
    }
}
