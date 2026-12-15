package com.bookworm.api.dto;

import java.util.List;

public record CartDto(
        String cartId,
        List<CartItemDto> items,
        int itemCount
) {}
