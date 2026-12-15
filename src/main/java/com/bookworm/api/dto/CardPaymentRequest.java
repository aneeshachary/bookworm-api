package com.bookworm.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CardPaymentRequest extends PaymentRequest {
    @NotBlank public String cardToken;
    @NotBlank public String nameOnCard;
    @NotBlank public String cvvToken;
    @NotBlank @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$") public String expiryDate;
}
