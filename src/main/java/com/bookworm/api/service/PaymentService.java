package com.bookworm.api.service;

import com.bookworm.api.dto.PaymentRequest;
import com.bookworm.api.dto.PaymentResponse;
import com.bookworm.api.entity.Order;
import com.bookworm.api.entity.Payment;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.OrderRepository;
import com.bookworm.api.repository.PaymentRepository;
import com.bookworm.api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final BookService bookService;

    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        Order order = orderRepository.findByPaymentSessionId(request.paymentSessionId)
                .orElseThrow(() -> new BadRequestException("Invalid payment session"));

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new BadRequestException("Order is not in a payable state");
        }

        Payment.PaymentMethod method = switch (request.method.toLowerCase()) {
            case "credit_card" -> Payment.PaymentMethod.CREDIT_CARD;
            case "debit_card"  -> Payment.PaymentMethod.DEBIT_CARD;
            case "upi"         -> Payment.PaymentMethod.UPI;
            case "wallet"      -> Payment.PaymentMethod.WALLET;
            default            -> throw new BadRequestException("Unsupported payment method: " + request.method);
        };

        // Simulate payment gateway — in production delegate to a PCI-compliant gateway
        String transactionId = UUID.randomUUID().toString();
        Payment.PaymentStatus status = Payment.PaymentStatus.SUCCESS;

        Payment payment = Payment.builder()
                .order(order).method(method).status(status)
                .amountPaid(order.getTotalAmount())
                .currency(order.getCurrency())
                .transactionId(transactionId)
                .build();
        paymentRepository.save(payment);

        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);

        var confirmedItems = order.getItems().stream()
                .map(oi -> bookService.toSummary(oi.getBook())).toList();

        return new PaymentResponse(payment.getId(), order.getId(),
                payment.getStatus().name().toLowerCase(),
                payment.getAmountPaid(), payment.getCurrency(),
                payment.getTransactionId(), payment.getPaidAt(), confirmedItems);
    }
}
