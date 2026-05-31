package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.CartTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartMapper implements IMapper<Cart, CartTO> {

    @Override
    public Cart mapToEntity(CartTO dto) {
        Cart cart = new Cart();
        return cart;
    }

    @Override
    public List<Cart> mapListDTOToEntityList(List<CartTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public CartTO mapToDTO(Cart entity) {
        List<CartItemTO> items = entity.getItems().stream()
                .map(this::mapItemToDTO)
                .toList();
        return new CartTO(entity.getId(), items);
    }

    @Override
    public List<CartTO> mapListEntitiesToDTO(List<Cart> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }

    private CartItemTO mapItemToDTO(CartItem item) {
        return new CartItemTO(item.getId(), item.getItemId(), item.getItemType(), item.getQuantity());
    }
}
