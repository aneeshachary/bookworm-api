package com.bookworm.api.dto;

public record AuthorDto(
        String authorId,
        String name,
        String avatarUrl,
        String bio
) {}
