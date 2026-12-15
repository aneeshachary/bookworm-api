package com.bookworm.api.dto;

public record ErrorResponse(
        String code,
        String message
) {}
