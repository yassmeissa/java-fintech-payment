package com.fintech.payment.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data @Builder
public class DashboardStats {
    private long totalPayments;
    private long successfulPayments;
    private long failedPayments;
    private long pendingPayments;
    private BigDecimal totalAmount;
    private BigDecimal successAmount;
    private double successRate;
    private long totalMerchants;
}
