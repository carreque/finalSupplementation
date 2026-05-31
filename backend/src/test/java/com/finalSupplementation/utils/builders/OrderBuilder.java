package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.utils.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderBuilder {

    private UUID id;
    private UUID cartId;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant createdAt;
    private List<OrderItem> items = new ArrayList<>();

    public OrderBuilder() {}

    public Order build() {
        Order order = new Order();
        order.setId(this.id);
        order.setCartId(this.cartId);
        order.setTotalAmount(this.totalAmount);
        order.setStatus(this.status);
        order.setCreatedAt(this.createdAt);
        order.setItems(this.items);
        return order;
    }

    public OrderBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public OrderBuilder withCartId(UUID cartId) {
        this.cartId = cartId;
        return this;
    }

    public OrderBuilder withTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    public OrderBuilder withStatus(OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderBuilder withCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public OrderBuilder withItems(List<OrderItem> items) {
        this.items = items;
        return this;
    }
}
