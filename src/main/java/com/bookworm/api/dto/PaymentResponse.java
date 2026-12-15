package com.bookworm.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PaymentResponse(
        String paymentId,
        String orderId,
        String status,
        BigDecimal amountPaid,
        String currency,
        String transactionId,
        Instant paidAt,
        List<BookSummaryDto> confirmedItems
) {}
