package com.bookworm.api.service;

import com.bookworm.api.dto.CartDto;
import com.bookworm.api.dto.CartItemDto;
import com.bookworm.api.dto.CartItemRequest;
import com.bookworm.api.entity.Book;
import com.bookworm.api.entity.Cart;
import com.bookworm.api.entity.CartItem;
import com.bookworm.api.entity.User;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.BookRepository;
import com.bookworm.api.repository.CartItemRepository;
import com.bookworm.api.repository.CartRepository;
import com.bookworm.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public CartDto getCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        return toDto(cart);
    }

    @Transactional
    public CartDto addItem(String userId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.bookId()));
        cartItemRepository.findByCartIdAndBookId(cart.getId(), book.getId())
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + request.quantity()),
                        () -> cartItemRepository.save(CartItem.builder()
                                .cart(cart).book(book).quantity(request.quantity()).build())
                );
        return toDto(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    public CartDto updateItem(String userId, String bookId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findByCartIdAndBookId(cart.getId(), bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return toDto(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    public CartDto removeItem(String userId, String bookId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findByCartIdAndBookId(cart.getId(), bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cartItemRepository.delete(item);
        return toDto(cartRepository.findById(cart.getId()).orElseThrow());
    }

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            return cartRepository.save(Cart.builder().user(user).build());
        });
    }

    CartDto toDto(Cart cart) {
        List<CartItemDto> items = cart.getItems().stream().map(this::toItemDto).toList();
        return new CartDto(cart.getId(), items, items.size());
    }

    CartItemDto toItemDto(CartItem ci) {
        Book b = ci.getBook();
        return new CartItemDto(b.getId(), b.getTitle(),
                b.getAuthor() != null ? b.getAuthor().getName() : null,
                b.getCoverImageUrl(),
                b.getFormat() != null ? b.getFormat().name().toLowerCase() : null,
                b.getGenres(), b.getPrice(), b.getCurrency(), b.getDeliveryDate(),
                ci.getQuantity());
    }
}
