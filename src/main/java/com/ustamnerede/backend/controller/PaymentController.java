package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.dto.request.PaymentDisputeRequest;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.CheckoutStartResponse;
import com.ustamnerede.backend.dto.response.PaymentConfigResponse;
import com.ustamnerede.backend.service.PaymentService;
import com.ustamnerede.backend.service.PaymentService.ClientContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final AppProperties properties;

    @GetMapping("/config")
    public PaymentConfigResponse config() {
        return paymentService.config();
    }

    @PostMapping("/bookings/{id}/deposit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public CheckoutStartResponse deposit(@PathVariable Long id, HttpServletRequest request) {
        return paymentService.startDeposit(id, client(request));
    }

    @PostMapping("/bookings/{id}/remaining")
    @PreAuthorize("hasRole('CUSTOMER')")
    public CheckoutStartResponse remaining(@PathVariable Long id, HttpServletRequest request) {
        return paymentService.startRemaining(id, client(request));
    }

    @PostMapping("/bookings/{id}/approve")
    @PreAuthorize("hasRole('CUSTOMER')")
    public BookingResponse approve(@PathVariable Long id) {
        return paymentService.approve(id);
    }

    @PostMapping("/bookings/{id}/dispute")
    @PreAuthorize("hasRole('CUSTOMER')")
    public BookingResponse dispute(@PathVariable Long id, @Valid @RequestBody PaymentDisputeRequest request) {
        return paymentService.dispute(id, request.reason());
    }

    @PostMapping("/callback/{conversationId}")
    public ResponseEntity<Void> callback(@PathVariable String conversationId,
                                         @RequestParam(required = false) String token) {
        String target = paymentService.handleCallback(conversationId, token);
        return ResponseEntity.status(HttpStatus.SEE_OTHER).header(HttpHeaders.LOCATION, target).build();
    }

    private ClientContext client(HttpServletRequest request) {
        String configured = properties.payment().publicUrl();
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        String baseUrl;
        if (configured != null && !configured.isBlank()) {
            baseUrl = configured;
        } else if (origin != null && origin.matches("https?://[A-Za-z0-9.:-]+")) {
            baseUrl = origin;
        } else {
            baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        }
        return new ClientContext(clientIp(request), baseUrl);
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = forwarded != null && !forwarded.isBlank() ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
        return ip.length() > 45 ? ip.substring(0, 45) : ip;
    }
}
