package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.BookingCancelRequest;
import com.ustamnerede.backend.dto.request.BookingCreateRequest;
import com.ustamnerede.backend.dto.request.BookingStatusUpdateRequest;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingCreateRequest request) {
        return bookingService.create(request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<BookingResponse> mine(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return bookingService.listMine(page, size);
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public PageResponse<BookingResponse> forProvider(@RequestParam(required = false) BookingStatus status,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return bookingService.listForProvider(status, page, size);
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id) {
        return bookingService.get(id);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('PROVIDER')")
    public BookingResponse updateStatus(@PathVariable Long id, @Valid @RequestBody BookingStatusUpdateRequest request) {
        return bookingService.updateStatus(id, request);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public BookingResponse cancel(@PathVariable Long id, @Valid @RequestBody(required = false) BookingCancelRequest request) {
        return bookingService.cancel(id, request);
    }
}
