package com.bookworm.api.dto;

import java.time.Instant;
import java.util.List;

public record OrderDto(
        String orderId,
        String status,
        List<CartItemDto> items,
        AddressDto address,
        OrderSummaryDto summary,
        Instant createdAt
) {}
