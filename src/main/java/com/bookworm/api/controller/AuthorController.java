package com.bookworm.api.controller;

import com.bookworm.api.dto.AuthorDto;
import com.bookworm.api.dto.BookListResponse;
import com.bookworm.api.service.AuthorService;
import com.bookworm.api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;
    private final BookService bookService;

    @GetMapping("/{authorId}")
    public ResponseEntity<AuthorDto> getAuthor(@PathVariable String authorId) {
        return ResponseEntity.ok(authorService.getAuthor(authorId));
    }

    @GetMapping("/{authorId}/books")
    public ResponseEntity<BookListResponse> listBooksByAuthor(
            @PathVariable String authorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(bookService.listByAuthor(authorId, page, pageSize));
    }
}
