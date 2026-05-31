package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.CartTO;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CartTOBuilder {

    private UUID id;
    private List<CartItemTO> items = new ArrayList<>();

    public CartTOBuilder() {}

    public CartTO build() {
        return new CartTO(this.id, this.items);
    }

    public CartTOBuilder withId(UUID id) {
        this.id = id;
        return this;
    }

    public CartTOBuilder withItems(List<CartItemTO> items) {
        this.items = items;
        return this;
    }
}
