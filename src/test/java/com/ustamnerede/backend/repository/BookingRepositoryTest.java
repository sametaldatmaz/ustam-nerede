package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BookingRepositoryTest extends RepositoryTestSupport {

    private static final LocalDateTime TEN_AM = LocalDateTime.of(2030, 5, 10, 10, 0);

    @Autowired
    private RandevuRepository randevuRepository;

    private Kullanici musteri;
    private Usta usta;
    private Kategori kategori;

    @BeforeEach
    void setUp() {
        kategori = persistCategory("Test Tesisat");
        usta = persistProvider("Test Şehri", true, kategori);
        musteri = persistUser(Rol.CUSTOMER);
    }

    @Test
    void detectsConflictInsideTimeWindow() {
        persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.CONFIRMED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusMinutes(59), TEN_AM.plusMinutes(59), null)).isTrue();
        assertThat(conflictBetween(TEN_AM.plusHours(1), TEN_AM.plusHours(3), null)).isFalse();
    }

    @Test
    void cancelledAndRejectedBookingsDoNotBlockTheSlot() {
        persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.CANCELLED);
        persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.REJECTED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), null)).isFalse();
    }

    @Test
    void bookingDoesNotConflictWithItself() {
        Randevu randevu = persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), randevu.getId())).isFalse();
    }

    @Test
    void otherProvidersBookingsDoNotConflict() {
        Usta otherProvider = persistProvider("Test Şehri", true, kategori);
        persistBooking(musteri, otherProvider, kategori, TEN_AM, RandevuDurumu.CONFIRMED);
        em.flush();

        assertThat(conflictBetween(TEN_AM.minusHours(1), TEN_AM.plusHours(1), null)).isFalse();
    }

    @Test
    void keepsAddressSnapshotWhenAddressIsEditedLater() {
        Randevu randevu = persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        em.flush();

        Adres adres = randevu.getAddress();
        adres.setAddressLine("Yeni Sokak No:99");
        adres.setActive(false);
        em.flush();
        em.clear();

        Randevu reloaded = em.find(Randevu.class, randevu.getId());
        assertThat(reloaded.getAddressLine()).isEqualTo("Moda Cad. No:1");
        assertThat(reloaded.getAddressCity()).isEqualTo("İstanbul");
        assertThat(reloaded.getAddressDistrict()).isEqualTo("Kadıköy");
    }

    @Test
    void listsOnlyOwnBookingsForCustomerAndProvider() {
        Kullanici otherCustomer = persistUser(Rol.CUSTOMER);
        Usta otherProvider = persistProvider("Test Şehri", true, kategori);
        Randevu mine = persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        Randevu notMine = persistBooking(otherCustomer, otherProvider, kategori, TEN_AM, RandevuDurumu.PENDING);
        em.flush();

        assertThat(randevuRepository.findAllByCustomerId(musteri.getId(), Pageable.unpaged()))
                .containsExactly(mine).doesNotContain(notMine);
        assertThat(randevuRepository.findAllByProviderId(usta.getId(), Pageable.unpaged()))
                .containsExactly(mine).doesNotContain(notMine);
    }

    @Test
    void filtersProviderBookingsByStatus() {
        persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        Randevu completed = persistBooking(musteri, usta, kategori, TEN_AM.minusDays(3), RandevuDurumu.COMPLETED);
        em.flush();

        assertThat(randevuRepository.findAllByProviderIdAndStatus(
                usta.getId(), RandevuDurumu.COMPLETED, Pageable.unpaged()))
                .containsExactly(completed);
    }

    @Test
    void incrementsVersionOnUpdate() {
        Randevu randevu = persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        em.flush();
        long initialVersion = randevu.getVersion();

        randevu.setStatus(RandevuDurumu.CONFIRMED);
        em.flush();

        assertThat(randevu.getVersion()).isEqualTo(initialVersion + 1);
    }

    @Test
    void loadsDetailedBooking() {
        Randevu randevu = persistBooking(musteri, usta, kategori, TEN_AM, RandevuDurumu.PENDING);
        em.flush();
        em.clear();

        assertThat(randevuRepository.detayliGetir(randevu.getId()))
                .hasValueSatisfying(bulunan -> {
                    assertThat(bulunan.getCustomer().getId()).isEqualTo(musteri.getId());
                    assertThat(bulunan.getProvider().getUser().getId()).isEqualTo(usta.getUser().getId());
                });
    }

    private boolean conflictBetween(LocalDateTime from, LocalDateTime to, Long haricId) {
        return randevuRepository.cakismaVarMi(usta.getId(), RandevuDurumu.ACTIVE, from, to, haricId);
    }
}
