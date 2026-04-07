package com.fintech.payment.service;

import com.fintech.payment.dto.request.PaymentRequest;
import com.fintech.payment.dto.response.DashboardStats;
import com.fintech.payment.dto.response.PaymentResponse;
import com.fintech.payment.entity.Merchant;
import com.fintech.payment.entity.Payment;
import com.fintech.payment.entity.Transaction;
import com.fintech.payment.entity.User;
import com.fintech.payment.enums.PaymentStatus;
import com.fintech.payment.enums.TransactionType;
import com.fintech.payment.exception.ResourceNotFoundException;
import com.fintech.payment.repository.MerchantRepository;
import com.fintech.payment.repository.PaymentRepository;
import com.fintech.payment.repository.TransactionRepository;
import com.fintech.payment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public PaymentResponse create(PaymentRequest request) {
        User user = getCurrentUser();
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found: " + request.getMerchantId()));

        Payment payment = Payment.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .status(PaymentStatus.PENDING)
                .description(request.getDescription())
                .referenceNumber(generateReference())
                .merchant(merchant)
                .user(user)
                .build();

        payment = paymentRepository.save(payment);

        Transaction tx = Transaction.builder()
                .payment(payment)
                .type(TransactionType.DEBIT)
                .amount(request.getAmount())
                .currency(payment.getCurrency())
                .note("Payment initiated")
                .build();
        transactionRepository.save(tx);

        processPaymentAsync(payment.getId());
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> findAll(PaymentStatus status, Long merchantId,
                                         LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return paymentRepository.findWithFilters(status, merchantId, from, to, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PaymentResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PaymentResponse findByReference(String reference) {
        Payment payment = paymentRepository.findByReferenceNumber(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + reference));
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public DashboardStats getStats() {
        long total = paymentRepository.count();
        long success = paymentRepository.countByStatus(PaymentStatus.SUCCESS);
        long failed = paymentRepository.countByStatus(PaymentStatus.FAILED);
        long pending = paymentRepository.countByStatus(PaymentStatus.PENDING);
        BigDecimal totalAmount = paymentRepository.sumAllAmounts();
        BigDecimal successAmount = paymentRepository.sumAmountByStatus(PaymentStatus.SUCCESS);
        long merchants = merchantRepository.count();

        double successRate = total == 0 ? 0
                : BigDecimal.valueOf(success * 100.0 / total)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue();

        return DashboardStats.builder()
                .totalPayments(total)
                .successfulPayments(success)
                .failedPayments(failed)
                .pendingPayments(pending)
                .totalAmount(totalAmount)
                .successAmount(successAmount)
                .successRate(successRate)
                .totalMerchants(merchants)
                .build();
    }

    /**
     * Simulates async payment processing with a 3-second delay.
     * In production this would integrate with a real payment gateway.
     */
    @Async
    @Transactional
    public void processPaymentAsync(Long paymentId) {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        if (payment == null || payment.getStatus() != PaymentStatus.PENDING) return;

        // Simulate 85% success rate
        boolean success = Math.random() < 0.85;
        payment.setStatus(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        paymentRepository.save(payment);

        Transaction tx = Transaction.builder()
                .payment(payment)
                .type(success ? TransactionType.CREDIT : TransactionType.DEBIT)
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .note(success ? "Payment processed successfully" : "Payment processing failed")
                .build();
        transactionRepository.save(tx);

        log.info("Payment {} processed: {}", payment.getReferenceNumber(), payment.getStatus());
    }

    private Payment getOrThrow(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private String generateReference() {
        return "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .status(p.getStatus())
                .description(p.getDescription())
                .referenceNumber(p.getReferenceNumber())
                .merchantId(p.getMerchant().getId())
                .merchantName(p.getMerchant().getName())
                .userId(p.getUser().getId())
                .userEmail(p.getUser().getEmail())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
