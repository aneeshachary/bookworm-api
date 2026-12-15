package com.bookworm.api.controller;

import com.bookworm.api.dto.BookDetailDto;
import com.bookworm.api.dto.BookListResponse;
import com.bookworm.api.dto.BookSummaryDto;
import com.bookworm.api.dto.RecommendationsResponse;
import com.bookworm.api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/books")
    public ResponseEntity<BookListResponse> listBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) BigDecimal priceMin,
            @RequestParam(required = false) BigDecimal priceMax,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(bookService.listBooks(
                q, category, language, format, priceMin, priceMax, sortBy, page, pageSize));
    }

    @GetMapping("/books/recommendations")
    public ResponseEntity<RecommendationsResponse> getRecommendations() {
        return ResponseEntity.ok(bookService.getRecommendations());
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<BookDetailDto> getBook(@PathVariable String bookId) {
        return ResponseEntity.ok(bookService.getBook(bookId));
    }

    @GetMapping("/books/{bookId}/related")
    public ResponseEntity<List<BookSummaryDto>> getRelatedBooks(@PathVariable String bookId) {
        return ResponseEntity.ok(bookService.getRelatedBooks(bookId));
    }
}
