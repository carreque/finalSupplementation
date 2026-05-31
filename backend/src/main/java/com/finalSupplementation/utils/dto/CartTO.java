package com.finalSupplementation.utils.dto;

import java.util.List;
import java.util.UUID;

public record CartTO(
        UUID id,
        List<CartItemTO> items
) {
}
