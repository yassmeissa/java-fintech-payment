package com.fintech.payment.controller;

import com.fintech.payment.dto.request.MerchantRequest;
import com.fintech.payment.dto.response.ApiResponse;
import com.fintech.payment.dto.response.MerchantResponse;
import com.fintech.payment.service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    /**
     * POST /api/merchants  [ADMIN only]
     */
    @PostMapping
    public ResponseEntity<ApiResponse<MerchantResponse>> create(@Valid @RequestBody MerchantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Merchant created", merchantService.create(request)));
    }

    /**
     * GET /api/merchants  [ADMIN only]
     * Paginated list of all merchants
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<MerchantResponse>>> findAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(merchantService.findAll(pageable)));
    }

    /**
     * GET /api/merchants/active  [Public]
     * Returns only active merchants (used to populate payment form dropdowns)
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<MerchantResponse>>> findActive() {
        return ResponseEntity.ok(ApiResponse.ok(merchantService.findAllActive()));
    }

    /**
     * GET /api/merchants/{id}  [ADMIN only]
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MerchantResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(merchantService.findById(id)));
    }

    /**
     * PUT /api/merchants/{id}  [ADMIN only]
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MerchantResponse>> update(
            @PathVariable Long id, @Valid @RequestBody MerchantRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Merchant updated", merchantService.update(id, request)));
    }

    /**
     * DELETE /api/merchants/{id}  [ADMIN only] — soft delete (sets active=false)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        merchantService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Merchant deactivated", null));
    }
}
