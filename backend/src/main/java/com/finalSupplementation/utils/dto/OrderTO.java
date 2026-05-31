package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderTO(
        UUID id,
        UUID cartId,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt,
        List<OrderItemTO> items
) {
}
