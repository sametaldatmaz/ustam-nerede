package com.ustamnerede.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/** Usta profili. Fiyat alanı bilinçli olarak yoktur (teklif sistemi yok). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "provider_profiles")
public class ProviderProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** Uzmanlık başlığı, örn. "Elektrik Ustası". */
    @Column(length = 80)
    private String headline;

    /** Profil fotoğrafının https adresi. */
    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(length = 2000)
    private String bio;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(nullable = false, length = 60)
    private String city;

    @Column(length = 60)
    private String district;

    /** Admin onayı olmadan usta herkese açık listede görünmez. */
    @Column(nullable = false)
    private boolean approved = false;

    @Column(nullable = false)
    private boolean available = true;

    @Column(name = "average_rating", nullable = false, precision = 3, scale = 2)
    private BigDecimal averageRating = BigDecimal.ZERO;

    @Column(name = "review_count", nullable = false)
    private int reviewCount = 0;

    // Listelerde her usta için ayrı sorgu yerine kategoriler toplu (IN ...) yüklenir.
    @BatchSize(size = 50)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "provider_categories",
            joinColumns = @JoinColumn(name = "provider_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<Category> categories = new HashSet<>();
}
