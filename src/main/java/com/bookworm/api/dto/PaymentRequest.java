package com.bookworm.api.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "method")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CardPaymentRequest.class,   name = "credit_card"),
    @JsonSubTypes.Type(value = CardPaymentRequest.class,   name = "debit_card"),
    @JsonSubTypes.Type(value = UpiPaymentRequest.class,    name = "upi"),
    @JsonSubTypes.Type(value = WalletPaymentRequest.class, name = "wallet")
})
public abstract class PaymentRequest {
    @NotBlank public String paymentSessionId;
    @NotBlank public String method;
}
