package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Address;
import com.ustamnerede.backend.entity.Booking;
import com.ustamnerede.backend.entity.Category;
import com.ustamnerede.backend.entity.ProviderProfile;
import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Repository testleri gerçek MySQL (ustam_nerede_test) üzerinde, Flyway şemasıyla çalışır.
 * Her test kendi transaction'ında koşar ve sonunda geri alınır.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
abstract class RepositoryTestSupport {

    @Autowired
    protected TestEntityManager em;

    protected User persistUser(Role role) {
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("Kullanıcı");
        user.setEmail(UUID.randomUUID() + "@test.local");
        user.setPasswordHash("$2a$10$abcdefghijklmnopqrstuuabcdefghijklmnopqrstuvwxyzABCDE");
        user.setRole(role);
        return em.persist(user);
    }

    protected Category persistCategory(String name) {
        Category category = new Category();
        category.setName(name);
        return em.persist(category);
    }

    protected ProviderProfile persistProvider(String city, boolean approved, Category... categories) {
        ProviderProfile provider = new ProviderProfile();
        provider.setUser(persistUser(Role.PROVIDER));
        provider.setCity(city);
        provider.setApproved(approved);
        for (Category category : categories) {
            provider.getCategories().add(category);
        }
        return em.persist(provider);
    }

    protected Address persistAddress(User owner) {
        Address address = new Address();
        address.setUser(owner);
        address.setTitle("Ev");
        address.setCity("İstanbul");
        address.setDistrict("Kadıköy");
        address.setAddressLine("Moda Cad. No:1");
        return em.persist(address);
    }

    protected Booking persistBooking(User customer, ProviderProfile provider, Category category,
                                     LocalDateTime scheduledAt, BookingStatus status) {
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setProvider(provider);
        booking.setCategory(category);
        booking.applyAddressSnapshot(persistAddress(customer));
        booking.setScheduledAt(scheduledAt);
        booking.setDescription("Mutfak lavabosu su kaçırıyor.");
        booking.setStatus(status);
        return em.persist(booking);
    }
}
