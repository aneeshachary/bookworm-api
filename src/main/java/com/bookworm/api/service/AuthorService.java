package com.bookworm.api.service;

import com.bookworm.api.dto.AuthorDto;
import com.bookworm.api.entity.Author;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorDto getAuthor(String authorId) {
        Author a = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + authorId));
        return new AuthorDto(a.getId(), a.getName(), a.getAvatarUrl(), a.getBio());
    }
}
