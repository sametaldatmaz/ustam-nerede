package com.ustamnerede.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Yöneticinin itiraz kararı. items boşsa ustanın ücreti aynen onaylanır; doluysa ücret bu kalemlerle düzeltilir.
 * Her iki durumda kalan tutar müşterinin kayıtlı kartından çekilir.
 */
public record AdminPaymentResolveRequest(
        @Valid
        @Size(max = 20, message = "En fazla 20 ücret kalemi girilebilir.")
        List<PriceItemRequest> items) {
}
