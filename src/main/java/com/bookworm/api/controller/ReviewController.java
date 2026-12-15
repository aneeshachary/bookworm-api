package com.bookworm.api.controller;

import com.bookworm.api.dto.ReviewDto;
import com.bookworm.api.dto.ReviewListResponse;
import com.bookworm.api.dto.ReviewRequest;
import com.bookworm.api.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/books/{bookId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<ReviewListResponse> listReviews(
            @PathVariable String bookId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(reviewService.listReviews(bookId, page, pageSize));
    }

    @PostMapping
    public ResponseEntity<ReviewDto> createReview(
            @PathVariable String bookId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(bookId, userDetails.getUsername(), request));
    }
}
