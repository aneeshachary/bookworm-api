package com.bookworm.api.controller;

import com.bookworm.api.dto.CartDto;
import com.bookworm.api.dto.CartItemRequest;
import com.bookworm.api.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.getCart(userDetails.getUsername()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> addItem(
            @Valid @RequestBody CartItemRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.addItem(userDetails.getUsername(), request));
    }

    @PatchMapping("/items/{bookId}")
    public ResponseEntity<CartDto> updateItem(
            @PathVariable String bookId,
            @RequestBody java.util.Map<String, Integer> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.updateItem(
                userDetails.getUsername(), bookId, body.get("quantity")));
    }

    @DeleteMapping("/items/{bookId}")
    public ResponseEntity<CartDto> removeItem(
            @PathVariable String bookId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.removeItem(userDetails.getUsername(), bookId));
    }
}
