package com.bookworm.api.dto;

import java.util.List;

public record BookListResponse(
        long total,
        int page,
        int pageSize,
        List<BookSummaryDto> items
) {}
