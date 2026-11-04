package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProviderProfileRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private ProviderProfileRepository providerRepository;

    @Test
    void publicListingShowsOnlyApprovedAndEnabledProviders() {
        Category category = persistCategory("Test Boya");
        ProviderProfile approved = persistProvider("Test Şehri", true, category);
        ProviderProfile pending = persistProvider("Test Şehri", false, category);
        ProviderProfile disabled = persistProvider("Test Şehri", true, category);
        disabled.getUser().setEnabled(false);
        em.flush();

        assertThat(providerRepository.searchListed(category.getId(), null, Pageable.unpaged()))
                .containsExactly(approved)
                .doesNotContain(pending, disabled);
        assertThat(providerRepository.findListedById(approved.getId())).isPresent();
        assertThat(providerRepository.findListedById(pending.getId())).isEmpty();
        assertThat(providerRepository.findListedById(disabled.getId())).isEmpty();
    }

    @Test
    void filtersByCategoryAndCity() {
        Category plumbing = persistCategory("Test Tesisat");
        Category electric = persistCategory("Test Elektrik");
        ProviderProfile plumberA = persistProvider("Test Ankara", true, plumbing);
        ProviderProfile plumberB = persistProvider("Test İzmir", true, plumbing, electric);
        ProviderProfile electrician = persistProvider("Test Ankara", true, electric);
        em.flush();

        assertThat(providerRepository.searchListed(plumbing.getId(), null, Pageable.unpaged()))
                .containsExactlyInAnyOrder(plumberA, plumberB);
        assertThat(providerRepository.searchListed(electric.getId(), "Test Ankara", Pageable.unpaged()))
                .containsExactly(electrician);
        assertThat(providerRepository.searchListed(null, "Test İzmir", Pageable.unpaged()))
                .containsExactly(plumberB);
    }

    @Test
    void inactiveCategoryDoesNotMatchFilter() {
        Category retired = persistCategory("Test Eski Kategori");
        persistProvider("Test Şehri", true, retired);
        retired.setActive(false);
        em.flush();

        assertThat(providerRepository.searchListed(retired.getId(), null, Pageable.unpaged())).isEmpty();
    }

    @Test
    void userCanHaveOnlyOneProviderProfile() {
        ProviderProfile existing = persistProvider("Test Şehri", false);
        em.flush();

        ProviderProfile second = new ProviderProfile();
        second.setUser(existing.getUser());
        second.setCity("Test Şehri");

        // IDENTITY anahtarda INSERT persist anında çalışır; bu yüzden ikisi birlikte sarılır.
        assertThatThrownBy(() -> {
            em.persist(second);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void findsProfileOfUser() {
        ProviderProfile provider = persistProvider("Test Şehri", false);
        em.flush();

        assertThat(providerRepository.findByUserId(provider.getUser().getId())).contains(provider);
        assertThat(providerRepository.findByIdForUpdate(provider.getId())).contains(provider);
    }
}
