package com.bookworm.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotBlank String bookId,
        @NotNull @Min(1) Integer quantity
) {}
