package com.ustamnerede.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usta_fotograflari")
public class UstaFotografi {

    @Id
    @Column(name = "provider_id")
    private Long providerId;

    @Column(nullable = false, columnDefinition = "mediumblob")
    private byte[] data;
}
