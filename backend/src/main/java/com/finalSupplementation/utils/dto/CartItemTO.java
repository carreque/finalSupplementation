package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.ItemType;

import java.util.UUID;

public record CartItemTO(
        UUID id,
        UUID itemId,
        ItemType itemType,
        Integer quantity
) {
}
