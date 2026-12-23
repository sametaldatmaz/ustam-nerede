package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.AdminFlagRequest;
import com.ustamnerede.backend.dto.request.AdminPaymentResolveRequest;
import com.ustamnerede.backend.dto.request.ApplicationRejectRequest;
import com.ustamnerede.backend.dto.response.AdminApplicationResponse;
import com.ustamnerede.backend.dto.response.AdminProviderResponse;
import com.ustamnerede.backend.dto.response.AdminStatsResponse;
import com.ustamnerede.backend.dto.response.BookingResponse;
import com.ustamnerede.backend.dto.response.CategoryResponse;
import com.ustamnerede.backend.dto.response.PageResponse;
import com.ustamnerede.backend.dto.response.UserResponse;
import com.ustamnerede.backend.entity.ProviderDocument;
import com.ustamnerede.backend.entity.enums.BookingStatus;
import com.ustamnerede.backend.entity.enums.DocumentType;
import com.ustamnerede.backend.entity.enums.Role;
import com.ustamnerede.backend.service.AdminService;
import com.ustamnerede.backend.service.CategoryService;
import com.ustamnerede.backend.service.PaymentService;
import com.ustamnerede.backend.service.ProviderApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ProviderApplicationService applicationService;
    private final CategoryService categoryService;
    private final PaymentService paymentService;

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/users")
    public PageResponse<UserResponse> users(@RequestParam(required = false) Role role,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return adminService.users(role, page, size);
    }

    @PutMapping("/users/{id}/enabled")
    public UserResponse setUserEnabled(@PathVariable Long id, @Valid @RequestBody AdminFlagRequest request) {
        return adminService.setUserEnabled(id, request.value());
    }

    @GetMapping("/providers")
    public PageResponse<AdminProviderResponse> providers(@RequestParam(required = false) Boolean approved,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return adminService.providers(approved, page, size);
    }

    @PutMapping("/providers/{id}/approval")
    public AdminProviderResponse setProviderApproved(@PathVariable Long id, @Valid @RequestBody AdminFlagRequest request) {
        return adminService.setProviderApproved(id, request.value());
    }

    @GetMapping("/applications")
    public PageResponse<AdminApplicationResponse> applications(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size) {
        return applicationService.pending(page, size);
    }

    @GetMapping("/providers/{id}/application")
    public AdminApplicationResponse application(@PathVariable Long id) {
        return applicationService.get(id);
    }

    @PutMapping("/providers/{id}/rejection")
    public AdminApplicationResponse rejectApplication(@PathVariable Long id,
                                                      @Valid @RequestBody ApplicationRejectRequest request) {
        return applicationService.reject(id, request.reason());
    }

    @GetMapping("/providers/{id}/documents/{type}")
    public ResponseEntity<byte[]> document(@PathVariable Long id, @PathVariable DocumentType type) {
        ProviderDocument document = applicationService.document(id, type);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .body(document.getData());
    }

    @GetMapping("/bookings")
    public PageResponse<BookingResponse> bookings(@RequestParam(required = false) BookingStatus status,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return adminService.bookings(status, page, size);
    }

    @GetMapping("/payments/issues")
    public PageResponse<BookingResponse> paymentIssues(@RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return paymentService.listIssues(page, size);
    }

    @PostMapping("/payments/bookings/{id}/resolve")
    public BookingResponse resolvePayment(@PathVariable Long id, @Valid @RequestBody AdminPaymentResolveRequest request) {
        return paymentService.resolveDispute(id, request.items());
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return categoryService.listAll();
    }
}
