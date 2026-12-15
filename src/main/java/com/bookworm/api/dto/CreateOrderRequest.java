package com.bookworm.api.dto;

public record CreateOrderRequest(
        String addressId,
        AddressRequest newAddress,
        String couponCode
) {}
