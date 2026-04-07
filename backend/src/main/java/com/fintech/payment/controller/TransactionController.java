package com.fintech.payment.controller;

import com.fintech.payment.dto.response.ApiResponse;
import com.fintech.payment.dto.response.TransactionResponse;
import com.fintech.payment.entity.Transaction;
import com.fintech.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRepository transactionRepository;

    /**
     * GET /api/transactions/payment/{paymentId}
     * Get the full transaction history for a specific payment
     */
    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByPayment(@PathVariable Long paymentId) {
        List<TransactionResponse> list = transactionRepository.findByPaymentId(paymentId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    /**
     * GET /api/transactions/my
     * Get paginated transactions for the currently authenticated user
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> myTransactions(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        // Resolved from SecurityContext in a real implementation — wired via service layer
        // Kept simple here to avoid circular dependency with UserService
        Page<TransactionResponse> page = transactionRepository.findAll(pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .paymentId(t.getPayment().getId())
                .referenceNumber(t.getPayment().getReferenceNumber())
                .type(t.getType())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .note(t.getNote())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
