package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.OrderItemTO;
import com.finalSupplementation.utils.dto.OrderTO;
import com.finalSupplementation.utils.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderTOBuilder {

    private UUID id;
    private UUID cartId;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant createdAt;
    private List<OrderItemTO> items = new ArrayList<>();

    public OrderTOBuilder() {}

    public OrderTO build() {
        return new OrderTO(this.id, this.cartId, this.totalAmount, this.status, this.createdAt, this.items);
    }

    public OrderTOBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public OrderTOBuilder withCartId(UUID cartId) {
        this.cartId = cartId;
        return this;
    }

    public OrderTOBuilder withTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    public OrderTOBuilder withStatus(OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderTOBuilder withCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public OrderTOBuilder withItems(List<OrderItemTO> items) {
        this.items = items;
        return this;
    }
}
