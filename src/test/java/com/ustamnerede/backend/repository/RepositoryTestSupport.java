package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Adres;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;
import com.ustamnerede.backend.entity.enums.Rol;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
abstract class RepositoryTestSupport {

    @Autowired
    protected TestEntityManager em;

    protected Kullanici persistUser(Rol role) {
        Kullanici kullanici = new Kullanici();
        kullanici.setFirstName("Test");
        kullanici.setLastName("Kullanıcı");
        kullanici.setEmail(UUID.randomUUID() + "@test.local");
        kullanici.setPasswordHash("$2a$10$abcdefghijklmnopqrstuuabcdefghijklmnopqrstuvwxyzABCDE");
        kullanici.setRole(role);
        return em.persist(kullanici);
    }

    protected Kategori persistCategory(String name) {
        Kategori kategori = new Kategori();
        kategori.setName(name);
        return em.persist(kategori);
    }

    protected Usta persistProvider(String il, boolean onayli, Kategori... kategoriler) {
        Usta usta = new Usta();
        usta.setUser(persistUser(Rol.PROVIDER));
        usta.setCity(il);
        usta.setApproved(onayli);
        for (Kategori kategori : kategoriler) {
            usta.getCategories().add(kategori);
        }
        return em.persist(usta);
    }

    protected Adres persistAddress(Kullanici owner) {
        Adres adres = new Adres();
        adres.setUser(owner);
        adres.setTitle("Ev");
        adres.setCity("İstanbul");
        adres.setDistrict("Kadıköy");
        adres.setAddressLine("Moda Cad. No:1");
        return em.persist(adres);
    }

    protected Randevu persistBooking(Kullanici musteri, Usta usta, Kategori kategori,
                                     LocalDateTime randevuZamani, RandevuDurumu durum) {
        Randevu randevu = new Randevu();
        randevu.setCustomer(musteri);
        randevu.setProvider(usta);
        randevu.setCategory(kategori);
        randevu.adresiKopyala(persistAddress(musteri));
        randevu.setScheduledAt(randevuZamani);
        randevu.setDescription("Mutfak lavabosu su kaçırıyor.");
        randevu.setStatus(durum);
        return em.persist(randevu);
    }
}
