package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.OrderItemTO;
import com.finalSupplementation.utils.enums.ItemType;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItemTOBuilder {

    private UUID id;
    private UUID itemId;
    private String name;
    private ItemType itemType;
    private Integer quantity;
    private BigDecimal unitPrice;

    public OrderItemTOBuilder() {}

    public OrderItemTO build() {
        return new OrderItemTO(this.id, this.itemId, this.name, this.itemType, this.quantity, this.unitPrice);
    }

    public OrderItemTOBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public OrderItemTOBuilder withItemId(UUID itemId) {
        this.itemId = itemId;
        return this;
    }

    public OrderItemTOBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public OrderItemTOBuilder withItemType(ItemType itemType) {
        this.itemType = itemType;
        return this;
    }

    public OrderItemTOBuilder withQuantity(Integer quantity) {
        this.quantity = quantity;
        return this;
    }

    public OrderItemTOBuilder withUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }
}
