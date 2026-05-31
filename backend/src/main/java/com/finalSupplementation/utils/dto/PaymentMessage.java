package com.finalSupplementation.utils.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PaymentMessage(
        UUID orderId,
        UUID cartId,
        List<CartItemTO> items,
        Instant submittedAt
) {
}
