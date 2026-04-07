package com.fintech.payment.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class MerchantResponse {
    private Long id;
    private String name;
    private String description;
    private String email;
    private String phone;
    private boolean active;
    private LocalDateTime createdAt;
}
