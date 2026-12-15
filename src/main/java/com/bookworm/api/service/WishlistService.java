package com.bookworm.api.service;

import com.bookworm.api.dto.BookSummaryDto;
import com.bookworm.api.dto.WishlistResponse;
import com.bookworm.api.entity.Book;
import com.bookworm.api.entity.User;
import com.bookworm.api.entity.WishlistItem;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.BookRepository;
import com.bookworm.api.repository.UserRepository;
import com.bookworm.api.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    public WishlistResponse getWishlist(String userId, int page, int pageSize) {
        Page<WishlistItem> result = wishlistItemRepository.findByUserId(userId, PageRequest.of(page - 1, pageSize));
        return new WishlistResponse(result.getTotalElements(), page, pageSize,
                result.getContent().stream().map(wi -> bookService.toSummary(wi.getBook())).toList());
    }

    @Transactional
    public void addToWishlist(String userId, String bookId) {
        if (!wishlistItemRepository.existsByUserIdAndBookId(userId, bookId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
            wishlistItemRepository.save(WishlistItem.builder().user(user).book(book).build());
        }
    }

    @Transactional
    public void removeFromWishlist(String userId, String bookId) {
        WishlistItem item = wishlistItemRepository.findByUserIdAndBookId(userId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));
        wishlistItemRepository.delete(item);
    }
}
