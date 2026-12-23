package com.ustamnerede.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "provider_applications")
public class ProviderApplication {

    @Id
    @Column(name = "provider_id")
    private Long providerId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id")
    private ProviderProfile provider;

    @Column(name = "business_name", nullable = false, length = 120)
    private String businessName;

    @Column(name = "business_address", nullable = false)
    private String businessAddress;

    @Column(name = "tax_number", length = 10)
    private String taxNumber;

    @Column(name = "review_note", length = 500)
    private String reviewNote;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;
}
