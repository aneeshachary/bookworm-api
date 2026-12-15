package com.bookworm.api.dto;

import jakarta.validation.constraints.NotBlank;

public class WalletPaymentRequest extends PaymentRequest {
    @NotBlank public String walletId;
}
