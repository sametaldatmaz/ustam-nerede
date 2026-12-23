package com.ustamnerede.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminPaymentResolveRequest(
        @Valid
        @Size(max = 20, message = "En fazla 20 ücret kalemi girilebilir.")
        List<PriceItemRequest> items) {
}
