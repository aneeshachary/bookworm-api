package com.bookworm.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BookDetailDto(
        String bookId,
        String title,
        String authorName,
        String authorId,
        String coverImageUrl,
        String format,
        List<String> genres,
        BigDecimal price,
        String currency,
        LocalDate deliveryDate,
        String description,
        String publisherId,
        String publisherName,
        String language,
        Double rating,
        Integer copiesSold,
        AuthorDto author
) {}
