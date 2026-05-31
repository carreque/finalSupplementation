package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.ItemType;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemTO(
        UUID id,
        UUID itemId,
        String name,
        ItemType itemType,
        Integer quantity,
        BigDecimal unitPrice
) {
}
