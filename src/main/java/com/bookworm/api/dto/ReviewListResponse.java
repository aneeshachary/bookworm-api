package com.bookworm.api.dto;

import java.util.List;

public record ReviewListResponse(
        long total,
        int page,
        int pageSize,
        List<ReviewDto> items
) {}
