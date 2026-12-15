package com.bookworm.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderSummaryDto(
        List<CartItemDto> items,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal deliveryCharges,
        BigDecimal discount,
        BigDecimal totalAmount,
        String currency,
        String couponApplied
) {}
