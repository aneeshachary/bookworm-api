package com.bookworm.api.dto;

import java.time.Instant;

public record ReviewDto(
        String reviewId,
        String bookId,
        String userId,
        String userName,
        int rating,
        String body,
        Instant createdAt
) {}
