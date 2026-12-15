package com.bookworm.api.dto;

public record CreateOrderResponse(
        String orderId,
        String paymentSessionId,
        OrderSummaryDto summary
) {}
