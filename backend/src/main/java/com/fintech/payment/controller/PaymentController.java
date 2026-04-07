package com.fintech.payment.controller;

import com.fintech.payment.dto.request.PaymentRequest;
import com.fintech.payment.dto.response.ApiResponse;
import com.fintech.payment.dto.response.PaymentResponse;
import com.fintech.payment.enums.PaymentStatus;
import com.fintech.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/payments
     * Create a new payment (triggers async processing)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment created and is being processed", response));
    }

    /**
     * GET /api/payments?status=&merchantId=&from=&to=&page=&size=&sort=
     * List payments with optional filters and pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> listPayments(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<PaymentResponse> page = paymentService.findAll(status, merchantId, from, to, pageable);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    /**
     * GET /api/payments/{id}
     * Get payment by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.findById(id)));
    }

    /**
     * GET /api/payments/reference/{ref}
     * Get payment by reference number
     */
    @GetMapping("/reference/{ref}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getByReference(@PathVariable String ref) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.findByReference(ref)));
    }
}
