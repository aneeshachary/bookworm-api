package com.bookworm.api.service;

import com.bookworm.api.dto.ReviewDto;
import com.bookworm.api.dto.ReviewListResponse;
import com.bookworm.api.dto.ReviewRequest;
import com.bookworm.api.entity.Book;
import com.bookworm.api.entity.Review;
import com.bookworm.api.entity.User;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.BookRepository;
import com.bookworm.api.repository.ReviewRepository;
import com.bookworm.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReviewListResponse listReviews(String bookId, int page, int pageSize) {
        Page<Review> result = reviewRepository.findByBookId(bookId, PageRequest.of(page - 1, pageSize));
        return new ReviewListResponse(result.getTotalElements(), page, pageSize,
                result.getContent().stream().map(this::toDto).toList());
    }

    public ReviewDto createReview(String bookId, String userId, ReviewRequest request) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        if (reviewRepository.existsByBookIdAndUserId(bookId, userId)) {
            throw new BadRequestException("You have already reviewed this book");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Review review = Review.builder()
                .book(book).user(user)
                .rating(request.rating()).body(request.body())
                .build();
        Review saved = reviewRepository.save(review);
        return toDto(saved);
    }

    private ReviewDto toDto(Review r) {
        return new ReviewDto(r.getId(), r.getBook().getId(), r.getUser().getId(),
                r.getUser().getFirstName() + " " + r.getUser().getLastName(),
                r.getRating(), r.getBody(), r.getCreatedAt());
    }
}
