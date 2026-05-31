package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.utils.enums.ItemType;

import java.util.UUID;

public class CartItemBuilder {

    private UUID itemId;
    private ItemType itemType;
    private Integer quantity;
    private Cart cart;

    public CartItemBuilder() {}

    public CartItem build() {
        CartItem cartItem = new CartItem();
        cartItem.setItemId(this.itemId);
        cartItem.setItemType(this.itemType);
        cartItem.setQuantity(this.quantity);
        cartItem.setCart(this.cart);
        return cartItem;
    }

    public CartItemBuilder withItemId(UUID itemId) {
        this.itemId = itemId;
        return this;
    }

    public CartItemBuilder withItemType(ItemType itemType) {
        this.itemType = itemType;
        return this;
    }

    public CartItemBuilder withQuantity(Integer quantity) {
        this.quantity = quantity;
        return this;
    }

    public CartItemBuilder withCart(Cart cart) {
        this.cart = cart;
        return this;
    }
}
