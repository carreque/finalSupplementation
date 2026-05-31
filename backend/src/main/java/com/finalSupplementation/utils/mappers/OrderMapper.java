package com.finalSupplementation.utils.mappers;

import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.utils.dto.OrderItemTO;
import com.finalSupplementation.utils.dto.OrderTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class OrderMapper implements IMapper<Order, OrderTO> {

    private final ProductRepository productRepository;
    private final ClothesRepository clothesRepository;

    public OrderMapper(ProductRepository productRepository, ClothesRepository clothesRepository) {
        this.productRepository = productRepository;
        this.clothesRepository = clothesRepository;
    }

    @Override
    public Order mapToEntity(OrderTO dto) {
        Order order = new Order();
        order.setId(dto.id());
        order.setCartId(dto.cartId());
        order.setTotalAmount(dto.totalAmount());
        order.setStatus(dto.status());
        order.setCreatedAt(dto.createdAt());
        return order;
    }

    @Override
    public List<Order> mapListDTOToEntityList(List<OrderTO> dtos) {
        return dtos.stream().map(this::mapToEntity).toList();
    }

    @Override
    public OrderTO mapToDTO(Order entity) {
        List<OrderItemTO> items = entity.getItems().stream()
                .map(this::mapItemToDTO)
                .toList();
        return new OrderTO(
                entity.getId(),
                entity.getCartId(),
                entity.getTotalAmount(),
                entity.getStatus(),
                entity.getCreatedAt(),
                items
        );
    }

    @Override
    public List<OrderTO> mapListEntitiesToDTO(List<Order> entities) {
        return entities.stream().map(this::mapToDTO).toList();
    }

    private OrderItemTO mapItemToDTO(OrderItem item) {
        return new OrderItemTO(
                item.getId(),
                item.getItemId(),
                resolveName(item.getItemId(), item.getItemType()),
                item.getItemType(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }

    private String resolveName(UUID itemId, com.finalSupplementation.utils.enums.ItemType itemType) {
        return switch (itemType) {
            case PROTEIN, VITAMIN -> productRepository.findById(itemId)
                    .map(p -> p.getName())
                    .orElse(null);
            case HOODIE, TSHIRT, TROUSER -> clothesRepository.findById(itemId)
                    .map(c -> c.getName())
                    .orElse(null);
        };
    }
}
