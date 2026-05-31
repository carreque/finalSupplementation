package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.enums.ItemType;

import java.util.UUID;

public class CartItemTOBuilder {

    private UUID id;
    private UUID itemId;
    private ItemType itemType;
    private Integer quantity;

    public CartItemTOBuilder() {}

    public CartItemTO build() {
        return new CartItemTO(this.id, this.itemId, this.itemType, this.quantity);
    }

    public CartItemTOBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public CartItemTOBuilder withItemId(UUID itemId) {
        this.itemId = itemId;
        return this;
    }

    public CartItemTOBuilder withItemType(ItemType itemType) {
        this.itemType = itemType;
        return this;
    }

    public CartItemTOBuilder withQuantity(Integer quantity) {
        this.quantity = quantity;
        return this;
    }
}
