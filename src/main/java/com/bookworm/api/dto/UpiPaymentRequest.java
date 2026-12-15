package com.bookworm.api.dto;

import jakarta.validation.constraints.NotBlank;

public class UpiPaymentRequest extends PaymentRequest {
    @NotBlank public String upiId;
}
