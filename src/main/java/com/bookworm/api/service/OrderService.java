package com.bookworm.api.service;

import com.bookworm.api.dto.*;
import com.bookworm.api.entity.*;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final BookService bookService;

    public OrderSummaryDto getCheckoutSummary(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));
        return buildSummary(cart, null);
    }

    public OrderSummaryDto applyCoupon(String userId, String couponCode) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));
        Coupon coupon = couponRepository.findByCodeAndActiveTrue(couponCode)
                .orElseThrow(() -> new BadRequestException("Invalid or expired coupon: " + couponCode));
        return buildSummary(cart, coupon);
    }

    @Transactional
    public CreateOrderResponse createOrder(String userId, CreateOrderRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place an order with an empty cart");
        }

        Address address = resolveAddress(userId, request);
        Coupon coupon = request.couponCode() != null
                ? couponRepository.findByCodeAndActiveTrue(request.couponCode()).orElse(null)
                : null;

        OrderSummaryDto summary = buildSummary(cart, coupon);
        String paymentSessionId = UUID.randomUUID().toString();

        Order order = Order.builder()
                .user(userRepository.findById(userId).orElseThrow())
                .status(Order.OrderStatus.PENDING)
                .address(address)
                .subtotal(summary.subtotal())
                .tax(summary.tax())
                .deliveryCharges(summary.deliveryCharges())
                .discount(summary.discount())
                .totalAmount(summary.totalAmount())
                .currency(summary.currency())
                .couponApplied(coupon != null ? coupon.getCode() : null)
                .paymentSessionId(paymentSessionId)
                .build();

        cart.getItems().forEach(ci -> order.getItems().add(
                OrderItem.builder()
                        .order(order).book(ci.getBook())
                        .quantity(ci.getQuantity())
                        .unitPrice(ci.getBook().getPrice())
                        .deliveryDate(ci.getBook().getDeliveryDate())
                        .build()));

        Order saved = orderRepository.save(order);

        // Clear the cart after order creation
        cart.getItems().clear();
        cartRepository.save(cart);

        return new CreateOrderResponse(saved.getId(), paymentSessionId, summary);
    }

    public OrderListResponse listOrders(String userId, int page, int pageSize) {
        Page<Order> result = orderRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page - 1, pageSize));
        return new OrderListResponse(result.getTotalElements(), page, pageSize,
                result.getContent().stream().map(this::toDto).toList());
    }

    public OrderDto getOrder(String userId, String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order not found: " + orderId);
        }
        return toDto(order);
    }

    @Transactional
    public OrderDto cancelOrder(String userId, String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order not found: " + orderId);
        }
        if (order.getStatus() == Order.OrderStatus.SHIPPED
                || order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new BadRequestException("Cannot cancel an order that has been shipped or delivered");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        return toDto(orderRepository.save(order));
    }

    @Transactional
    public com.bookworm.api.dto.CartDto reorder(String userId, String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order not found: " + orderId);
        }
        order.getItems().forEach(item ->
                cartService.addItem(userId, new CartItemRequest(item.getBook().getId(), item.getQuantity())));
        return cartService.getCart(userId);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Address resolveAddress(String userId, CreateOrderRequest request) {
        if (request.addressId() != null) {
            return addressRepository.findById(request.addressId())
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + request.addressId()));
        }
        if (request.newAddress() != null) {
            User user = userRepository.findById(userId).orElseThrow();
            AddressRequest ar = request.newAddress();
            return addressRepository.save(Address.builder()
                    .user(user).firstName(ar.firstName()).lastName(ar.lastName())
                    .addressLine1(ar.addressLine1()).addressLine2(ar.addressLine2())
                    .city(ar.city()).pin(ar.pin()).state(ar.state()).country(ar.country())
                    .email(ar.email()).phone(ar.phone()).isDefault(false).build());
        }
        throw new BadRequestException("Either addressId or newAddress must be provided");
    }

    private OrderSummaryDto buildSummary(Cart cart, Coupon coupon) {
        List<CartItemDto> items = cart.getItems().stream().map(cartService::toItemDto).toList();
        BigDecimal subtotal = cart.getItems().stream()
                .map(ci -> ci.getBook().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.18")).setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal delivery = BigDecimal.ZERO;
        BigDecimal discount = coupon != null ? coupon.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal total = subtotal.add(tax).add(delivery).subtract(discount);
        String currency = cart.getItems().isEmpty() ? "INR"
                : cart.getItems().get(0).getBook().getCurrency();
        String couponCode = coupon != null ? coupon.getCode() : null;
        return new OrderSummaryDto(items, subtotal, tax, delivery, discount, total, currency, couponCode);
    }

    private OrderDto toDto(Order o) {
        List<CartItemDto> items = o.getItems().stream()
                .map(oi -> cartService.toItemDto(CartItem.builder()
                        .book(oi.getBook()).quantity(oi.getQuantity()).build()))
                .toList();
        AddressDto addressDto = o.getAddress() == null ? null : new AddressDto(
                o.getAddress().getId(), o.getAddress().getFirstName(), o.getAddress().getLastName(),
                o.getAddress().getAddressLine1(), o.getAddress().getAddressLine2(),
                o.getAddress().getCity(), o.getAddress().getPin(), o.getAddress().getState(),
                o.getAddress().getCountry(), o.getAddress().getEmail(), o.getAddress().getPhone(),
                Boolean.TRUE.equals(o.getAddress().getIsDefault()));
        OrderSummaryDto summary = new OrderSummaryDto(items, o.getSubtotal(), o.getTax(),
                o.getDeliveryCharges(), o.getDiscount(), o.getTotalAmount(),
                o.getCurrency(), o.getCouponApplied());
        return new OrderDto(o.getId(), o.getStatus().name().toLowerCase(), items, addressDto, summary, o.getCreatedAt());
    }
}
