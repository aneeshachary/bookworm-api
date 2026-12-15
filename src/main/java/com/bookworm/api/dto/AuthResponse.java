package com.bookworm.api.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        int expiresIn,
        String userId
) {}
