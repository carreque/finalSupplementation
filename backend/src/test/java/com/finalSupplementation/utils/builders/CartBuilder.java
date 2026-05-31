package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartBuilder {

    private List<CartItem> items = new ArrayList<>();

    public CartBuilder() {}

    public Cart build() {
        Cart cart = new Cart();
        cart.setItems(this.items);
        return cart;
    }

    public CartBuilder withItems(List<CartItem> items) {
        this.items = items;
        return this;
    }
}
