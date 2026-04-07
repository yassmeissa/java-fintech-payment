package com.fintech.payment.controller;

import com.fintech.payment.dto.response.ApiResponse;
import com.fintech.payment.dto.response.DashboardStats;
import com.fintech.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PaymentService paymentService;

    /**
     * GET /api/dashboard/stats  [ADMIN only]
     * Returns aggregated statistics: totals, success rate, amounts
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getStats()));
    }
}
