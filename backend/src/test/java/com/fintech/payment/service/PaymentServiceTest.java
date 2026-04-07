package com.fintech.payment.service;

import com.fintech.payment.dto.request.PaymentRequest;
import com.fintech.payment.dto.response.DashboardStats;
import com.fintech.payment.dto.response.PaymentResponse;
import com.fintech.payment.entity.Merchant;
import com.fintech.payment.entity.Payment;
import com.fintech.payment.entity.Transaction;
import com.fintech.payment.entity.User;
import com.fintech.payment.enums.PaymentStatus;
import com.fintech.payment.enums.Role;
import com.fintech.payment.enums.TransactionType;
import com.fintech.payment.exception.ResourceNotFoundException;
import com.fintech.payment.repository.MerchantRepository;
import com.fintech.payment.repository.PaymentRepository;
import com.fintech.payment.repository.TransactionRepository;
import com.fintech.payment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private MerchantRepository merchantRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private PaymentService paymentService;

    private User testUser;
    private Merchant testMerchant;
    private Payment testPayment;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L).email("user@example.com").fullName("Test User")
                .password("encoded").role(Role.USER).enabled(true).build();

        testMerchant = Merchant.builder()
                .id(1L).name("Acme Corp").email("acme@corp.com").active(true).build();

        testPayment = Payment.builder()
                .id(1L).amount(new BigDecimal("150.00")).currency("USD")
                .status(PaymentStatus.PENDING).referenceNumber("PAY-ABC123")
                .merchant(testMerchant).user(testUser)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        // Mock SecurityContext so getCurrentUser() works
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(testUser.getEmail());
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }

    @Test
    @DisplayName("create() returns PENDING payment with reference number")
    void create_success() {
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("150.00"));
        request.setCurrency("USD");
        request.setMerchantId(1L);
        request.setDescription("Test purchase");

        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(testMerchant));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(mock(Transaction.class));

        PaymentResponse response = paymentService.create(request);

        assertThat(response.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(response.getReferenceNumber()).isEqualTo("PAY-ABC123");
        assertThat(response.getMerchantId()).isEqualTo(1L);
        verify(paymentRepository).save(any(Payment.class));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("create() throws ResourceNotFoundException when merchant not found")
    void create_merchantNotFound() {
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("EUR");
        request.setMerchantId(99L);

        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(merchantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Merchant not found");
    }

    @Test
    @DisplayName("findById() throws ResourceNotFoundException for unknown id")
    void findById_notFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Payment not found");
    }

    @Test
    @DisplayName("findById() returns correct response")
    void findById_success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        PaymentResponse response = paymentService.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getAmount()).isEqualByComparingTo("150.00");
        assertThat(response.getCurrency()).isEqualTo("USD");
    }

    @Test
    @DisplayName("getStats() computes success rate correctly")
    void getStats_successRate() {
        when(paymentRepository.count()).thenReturn(10L);
        when(paymentRepository.countByStatus(PaymentStatus.SUCCESS)).thenReturn(8L);
        when(paymentRepository.countByStatus(PaymentStatus.FAILED)).thenReturn(1L);
        when(paymentRepository.countByStatus(PaymentStatus.PENDING)).thenReturn(1L);
        when(paymentRepository.sumAllAmounts()).thenReturn(new BigDecimal("1000.00"));
        when(paymentRepository.sumAmountByStatus(PaymentStatus.SUCCESS)).thenReturn(new BigDecimal("800.00"));
        when(merchantRepository.count()).thenReturn(3L);

        DashboardStats stats = paymentService.getStats();

        assertThat(stats.getTotalPayments()).isEqualTo(10L);
        assertThat(stats.getSuccessfulPayments()).isEqualTo(8L);
        assertThat(stats.getSuccessRate()).isEqualTo(80.0);
        assertThat(stats.getTotalAmount()).isEqualByComparingTo("1000.00");
    }

    @Test
    @DisplayName("processPaymentAsync() updates payment status to SUCCESS or FAILED")
    void processPaymentAsync_updatesStatus() throws InterruptedException {
        // Use a lenient spy to allow multiple runs
        Payment payment = Payment.builder()
                .id(2L).amount(new BigDecimal("50.00")).currency("GBP")
                .status(PaymentStatus.PENDING).referenceNumber("PAY-XYZ")
                .merchant(testMerchant).user(testUser).build();

        when(paymentRepository.findById(2L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(mock(Transaction.class));

        paymentService.processPaymentAsync(2L);

        assertThat(payment.getStatus()).isIn(PaymentStatus.SUCCESS, PaymentStatus.FAILED);
        verify(paymentRepository).save(payment);
    }
}
