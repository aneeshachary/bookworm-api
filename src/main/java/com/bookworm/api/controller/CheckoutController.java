package com.bookworm.api.controller;

import com.bookworm.api.dto.OrderSummaryDto;
import com.bookworm.api.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final OrderService orderService;

    @GetMapping("/summary")
    public ResponseEntity<OrderSummaryDto> getSummary(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.getCheckoutSummary(userDetails.getUsername()));
    }

    @PostMapping("/coupon")
    public ResponseEntity<OrderSummaryDto> applyCoupon(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.applyCoupon(userDetails.getUsername(), body.get("code")));
    }
}
