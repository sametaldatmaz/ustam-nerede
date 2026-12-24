package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Yorum;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewRepositoryTest extends RepositoryTestSupport {

    @Autowired
    private YorumRepository yorumRepository;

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
    void allowsOnlyOneReviewPerBooking() {
        Randevu randevu = completedBooking();
        persistReview(randevu, 5);
        em.flush();

        assertThat(yorumRepository.existsByBookingId(randevu.getId())).isTrue();

        assertThatThrownBy(() -> {
            persistReview(randevu, 4);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsRatingOutsideOneToFive() {
        Randevu randevu = completedBooking();

        assertThatThrownBy(() -> {
            persistReview(randevu, 6);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void rejectsZeroRating() {
        Randevu randevu = completedBooking();

        assertThatThrownBy(() -> {
            persistReview(randevu, 0);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    @Test
    void summarizesProviderRating() {
        persistReview(completedBooking(), 5);
        persistReview(completedBooking(), 4);
        persistReview(completedBooking(), 3);
        em.flush();

        PuanOzeti ozet = yorumRepository.puanOzetiHesapla(usta.getId());

        assertThat(ozet.count()).isEqualTo(3);
        assertThat(ozet.average()).isEqualTo(4.0);
        assertThat(yorumRepository.findAllByProviderId(usta.getId(), Pageable.unpaged())).hasSize(3);
    }

    @Test
    void summaryIsZeroWhenProviderHasNoReviews() {
        PuanOzeti ozet = yorumRepository.puanOzetiHesapla(usta.getId());

        assertThat(ozet.count()).isZero();
        assertThat(ozet.average()).isZero();
    }

    private Randevu completedBooking() {
        return persistBooking(musteri, usta, kategori, LocalDateTime.of(2030, 1, 1, 10, 0), RandevuDurumu.COMPLETED);
    }

    private void persistReview(Randevu randevu, int rating) {
        Yorum yorum = new Yorum();
        yorum.setBooking(randevu);
        yorum.setCustomer(musteri);
        yorum.setProvider(usta);
        yorum.setRating(rating);
        yorum.setComment("Test yorumu");
        em.persist(yorum);
    }
}
