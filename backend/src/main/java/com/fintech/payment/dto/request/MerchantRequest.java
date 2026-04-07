package com.fintech.payment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MerchantRequest {

    @NotBlank(message = "Merchant name is required")
    @Size(min = 2, max = 150)
    private String name;

    @Size(max = 255)
    private String description;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Size(max = 20)
    private String phone;
}
