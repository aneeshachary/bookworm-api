package com.bookworm.api.service;

import com.bookworm.api.dto.*;
import com.bookworm.api.entity.Author;
import com.bookworm.api.entity.Book;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.BookRepository;
import com.bookworm.api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.Locale;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookListResponse listBooks(String q, String category, String language,
                                      String format, BigDecimal priceMin, BigDecimal priceMax,
                                      String sortBy, int page, int pageSize) {
        Sort sort = switch (sortBy == null ? "relevance" : sortBy) {
            case "price_asc"  -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "newest"     -> Sort.by("id").descending();
            default           -> Sort.unsorted();
        };
        int safePage = Math.max(1, page);
int safePageSize = Math.max(1, pageSize);
q = (q == null || q.isBlank()) ? null : q.trim();

category = (category == null || category.isBlank())
        ? null : category.trim();

language = (language == null || language.isBlank())
        ? null : language.trim();

format = (format == null || format.isBlank())
        ? null : format.trim();
Pageable pageable = PageRequest.of(
        safePage - 1,
        safePageSize,
        sort
);
        final String searchQuery = q;
final String categoryFilter = category;
final String languageFilter = language;
final String formatFilter = format;

Specification<Book> spec = (root, query, cb) -> {

    List<Predicate> predicates = new ArrayList<>();

    if (searchQuery != null) {
        predicates.add(
            cb.like(
                cb.lower(root.get("title")),
                "%" + searchQuery.toLowerCase(Locale.ROOT) + "%"
            )
        );
    }

    if (categoryFilter != null) {
        predicates.add(
            cb.equal(
                root.get("category").get("slug"),
                categoryFilter
            )
        );
    }

    if (languageFilter != null) {
        predicates.add(
            cb.equal(
                root.get("language"),
                languageFilter
            )
        );
    }

    if (formatFilter != null) {
        predicates.add(
            cb.equal(
                root.get("format").as(String.class),
                formatFilter
            )
        );
    }

    if (priceMin != null) {
        predicates.add(
            cb.greaterThanOrEqualTo(
                root.get("price"),
                priceMin
            )
        );
    }

    if (priceMax != null) {
        predicates.add(
            cb.lessThanOrEqualTo(
                root.get("price"),
                priceMax
            )
        );
    }

    return cb.and(predicates.toArray(new Predicate[0]));
};

Page<Book> result = bookRepository.findAll(spec, pageable);
       return new BookListResponse(
        result.getTotalElements(),
        safePage,
        safePageSize,
        result.getContent()
              .stream()
              .map(this::toSummary)
              .toList()
);
    }

    public RecommendationsResponse getRecommendations() {
        Pageable top6 = PageRequest.of(0, 6);
        List<BookSummaryDto> recommended = bookRepository.findAll(PageRequest.of(0, 6))
                .getContent().stream().map(this::toSummary).toList();
        List<BookSummaryDto> bestsellers = bookRepository.findAll(PageRequest.of(0, 6,
                Sort.by("copiesSold").descending())).getContent().stream().map(this::toSummary).toList();
        List<BookSummaryDto> newLaunches = bookRepository.findAll(PageRequest.of(0, 6,
                Sort.by("id").descending())).getContent().stream().map(this::toSummary).toList();
        return new RecommendationsResponse(recommended, bestsellers, newLaunches);
    }

    public BookDetailDto getBook(String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        return toDetail(book);
    }

    public List<BookSummaryDto> getRelatedBooks(String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        return bookRepository.findByCategoryId(
                book.getCategory() != null ? book.getCategory().getId() : "",
                PageRequest.of(0, 6)).getContent().stream()
                .filter(b -> !b.getId().equals(bookId))
                .map(this::toSummary).toList();
    }

    public BookListResponse listByAuthor(String authorId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Book> result = bookRepository.findByAuthorId(authorId, pageable);
        return new BookListResponse(result.getTotalElements(), page, pageSize,
                result.getContent().stream().map(this::toSummary).toList());
    }

    public BookSummaryDto toSummary(Book b) {
        return new BookSummaryDto(
                b.getId(), b.getTitle(),
                b.getAuthor() != null ? b.getAuthor().getName() : null,
                b.getAuthor() != null ? b.getAuthor().getId() : null,
                b.getCoverImageUrl(),
                b.getFormat() != null ? b.getFormat().name().toLowerCase() : null,
                b.getGenres(), b.getPrice(), b.getCurrency(), b.getDeliveryDate());
    }

    private BookDetailDto toDetail(Book b) {
        Author a = b.getAuthor();
        AuthorDto authorDto = a == null ? null : new AuthorDto(a.getId(), a.getName(), a.getAvatarUrl(), a.getBio());
        return new BookDetailDto(
                b.getId(), b.getTitle(),
                a != null ? a.getName() : null,
                a != null ? a.getId() : null,
                b.getCoverImageUrl(),
                b.getFormat() != null ? b.getFormat().name().toLowerCase() : null,
                b.getGenres(), b.getPrice(), b.getCurrency(), b.getDeliveryDate(),
                b.getDescription(), b.getPublisherId(), b.getPublisherName(),
                b.getLanguage(), b.getRating(), b.getCopiesSold(), authorDto);
    }
}
