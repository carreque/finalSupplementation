package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.utils.enums.ItemType;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItemBuilder {

    private UUID id;
    private UUID itemId;
    private ItemType itemType;
    private Integer quantity;
    private BigDecimal unitPrice;
    private Order order;

    public OrderItemBuilder() {}

    public OrderItem build() {
        OrderItem orderItem = new OrderItem();
        orderItem.setId(this.id);
        orderItem.setItemId(this.itemId);
        orderItem.setItemType(this.itemType);
        orderItem.setQuantity(this.quantity);
        orderItem.setUnitPrice(this.unitPrice);
        orderItem.setOrder(this.order);
        return orderItem;
    }

    public OrderItemBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public OrderItemBuilder withItemId(UUID itemId) {
        this.itemId = itemId;
        return this;
    }

    public OrderItemBuilder withItemType(ItemType itemType) {
        this.itemType = itemType;
        return this;
    }

    public OrderItemBuilder withQuantity(Integer quantity) {
        this.quantity = quantity;
        return this;
    }

    public OrderItemBuilder withUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }

    public OrderItemBuilder withOrder(Order order) {
        this.order = order;
        return this;
    }
}
