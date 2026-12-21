package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Payment;
import com.ustamnerede.backend.entity.enums.PaymentRecordStatus;
import com.ustamnerede.backend.entity.enums.PaymentType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"booking"})
    Optional<Payment> findByConversationId(String conversationId);

    /** Kaporanın başarılı ödemesi (iade için iyzico ödeme numarası gerekir). */
    Optional<Payment> findFirstByBookingIdAndTypeAndStatusOrderByIdDesc(Long bookingId, PaymentType type, PaymentRecordStatus status);

    List<Payment> findAllByBookingIdOrderByIdAsc(Long bookingId);
}
