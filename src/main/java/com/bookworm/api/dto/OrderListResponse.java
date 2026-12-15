package com.bookworm.api.dto;

import java.util.List;

public record OrderListResponse(
        long total,
        int page,
        int pageSize,
        List<OrderDto> items
) {}
