package com.fintech.payment.dto.response;

import com.fintech.payment.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class TransactionResponse {
    private Long id;
    private Long paymentId;
    private String referenceNumber;
    private TransactionType type;
    private BigDecimal amount;
    private String currency;
    private String note;
    private LocalDateTime createdAt;
}
