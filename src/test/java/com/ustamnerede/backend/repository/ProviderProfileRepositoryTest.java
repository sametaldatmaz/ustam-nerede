package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProviderProfileRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private UstaRepository ustaRepository;

    @Test
    void publicListingShowsOnlyApprovedAndEnabledProviders() {
        Kategori kategori = persistCategory("Test Boya");
        Usta onayli = persistProvider("Test Şehri", true, kategori);
        Usta pending = persistProvider("Test Şehri", false, kategori);
        Usta disabled = persistProvider("Test Şehri", true, kategori);
        disabled.getUser().setEnabled(false);
        em.flush();

        assertThat(ustaRepository.ustaAra(kategori.getId(), null))
                .containsExactly(onayli)
                .doesNotContain(pending, disabled);
        assertThat(ustaRepository.ustaIncele(onayli.getId())).isPresent();
        assertThat(ustaRepository.ustaIncele(pending.getId())).isEmpty();
        assertThat(ustaRepository.ustaIncele(disabled.getId())).isEmpty();
    }

    @Test
    void filtersByCategoryAndCity() {
        Kategori plumbing = persistCategory("Test Tesisat");
        Kategori electric = persistCategory("Test Elektrik");
        Usta plumberA = persistProvider("Test Ankara", true, plumbing);
        Usta plumberB = persistProvider("Test İzmir", true, plumbing, electric);
        Usta electrician = persistProvider("Test Ankara", true, electric);
        em.flush();

        assertThat(ustaRepository.ustaAra(plumbing.getId(), null))
                .containsExactlyInAnyOrder(plumberA, plumberB);
        assertThat(ustaRepository.ustaAra(electric.getId(), "Test Ankara"))
                .containsExactly(electrician);
        assertThat(ustaRepository.ustaAra(null, "Test İzmir"))
                .containsExactly(plumberB);
    }

    @Test
    void inactiveCategoryDoesNotMatchFilter() {
        Kategori retired = persistCategory("Test Eski Kategori");
        persistProvider("Test Şehri", true, retired);
        retired.setActive(false);
        em.flush();

        assertThat(ustaRepository.ustaAra(retired.getId(), null)).isEmpty();
    }

    @Test
    void userCanHaveOnlyOneProviderProfile() {
        Usta existing = persistProvider("Test Şehri", false);
        em.flush();

        Usta second = new Usta();
        second.setUser(existing.getUser());
        second.setCity("Test Şehri");

        assertThatThrownBy(() -> {
            em.persist(second);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void findsProfileOfUser() {
        Usta usta = persistProvider("Test Şehri", false);
        em.flush();

        assertThat(ustaRepository.findByUserId(usta.getUser().getId())).contains(usta);
        assertThat(ustaRepository.kilitleyerekGetir(usta.getId())).contains(usta);
    }
}
