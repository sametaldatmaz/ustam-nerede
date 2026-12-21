package com.ustamnerede.backend.entity;

import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Müşterinin doğrudan seçtiği ustayla oluşturduğu randevu. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bookings")
public class Booking extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private ProviderProfile provider;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Setter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    // Adres anlık görüntüsü; yalnızca applyAddressSnapshot ile yazılır.
    @Setter(AccessLevel.NONE)
    @Column(name = "address_city", nullable = false, length = 60)
    private String addressCity;

    @Setter(AccessLevel.NONE)
    @Column(name = "address_district", nullable = false, length = 60)
    private String addressDistrict;

    @Setter(AccessLevel.NONE)
    @Column(name = "address_line", nullable = false, length = 255)
    private String addressLine;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // --- Ödeme (iyzico) ---

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "payment_status", nullable = false, length = 30)
    private PaymentStatus paymentStatus = PaymentStatus.NOT_REQUIRED;

    @Column(name = "deposit_amount", precision = 10, scale = 2)
    private BigDecimal depositAmount;

    /** Usta tarafından girilen kalemlerin toplamı (kapora dahil). */
    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /** Kaporanın ödendiği kartın iyzico jetonu; kart numarası değildir. */
    @Column(name = "card_token", length = 100)
    private String cardToken;

    @Column(name = "price_submitted_at")
    private LocalDateTime priceSubmittedAt;

    @Column(name = "charge_due_at")
    private LocalDateTime chargeDueAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /** Müşterinin itiraz gerekçesi ya da son tahsilat hatası. */
    @Column(name = "payment_note", length = 500)
    private String paymentNote;

    @BatchSize(size = 50)
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<BookingPriceItem> priceItems = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @Version
    @Column(nullable = false)
    private long version;

    /** Adresi bağlar ve o anki içeriğini randevuya kopyalar. */
    public void applyAddressSnapshot(Address source) {
        this.address = source;
        this.addressCity = source.getCity();
        this.addressDistrict = source.getDistrict();
        this.addressLine = source.getAddressLine();
    }

    /** Kapora düşüldükten sonra müşteriden alınacak tutar. */
    public BigDecimal remainingAmount() {
        if (totalAmount == null) {
            return null;
        }
        BigDecimal deposit = depositAmount == null ? BigDecimal.ZERO : depositAmount;
        return totalAmount.subtract(deposit).max(BigDecimal.ZERO);
    }
}
