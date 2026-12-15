package com.bookworm.api.repository;

import com.bookworm.api.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, String> {
    Page<Review> findByBookId(String bookId, Pageable pageable);
    boolean existsByBookIdAndUserId(String bookId, String userId);
}
