package com.bookworm.api.dto;

import java.util.List;

public record WishlistResponse(
        long total,
        int page,
        int pageSize,
        List<BookSummaryDto> items
) {}
