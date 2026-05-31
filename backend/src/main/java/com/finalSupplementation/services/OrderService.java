package com.finalSupplementation.services;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.OrderRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.utils.dto.OrderTO;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.finalSupplementation.utils.mappers.OrderMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductRepository productRepository;
    private final ClothesRepository clothesRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderMapper orderMapper,
                        ProductRepository productRepository,
                        ClothesRepository clothesRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productRepository = productRepository;
        this.clothesRepository = clothesRepository;
    }

    public OrderTO getOrder(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return orderMapper.mapToDTO(order);
    }

    public List<OrderTO> getAllOrders() {
        return orderMapper.mapListEntitiesToDTO(orderRepository.findAll());
    }

    public Order createFromCart(Cart cart) {
        return createFromCart(cart, OrderStatus.PENDING);
    }

    public Order createFromCart(Cart cart, OrderStatus status) {
        Order order = new Order();
        order.setCartId(cart.getId());
        order.setStatus(status);
        order.setCreatedAt(Instant.now());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            BigDecimal unitPrice = resolveUnitPrice(cartItem.getItemId(), cartItem.getItemType());

            OrderItem orderItem = new OrderItem();
            orderItem.setItemId(cartItem.getItemId());
            orderItem.setItemType(cartItem.getItemType());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setOrder(order);
            order.getItems().add(orderItem);

            total = total.add(unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));
        return orderRepository.save(order);
    }

    private BigDecimal resolveUnitPrice(UUID itemId, ItemType itemType) {
        Double price = switch (itemType) {
            case PROTEIN, VITAMIN -> productRepository.findById(itemId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + itemId))
                    .getPrice();
            case HOODIE, TSHIRT, TROUSER -> clothesRepository.findById(itemId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clothes not found: " + itemId))
                    .getPrice();
        };
        return BigDecimal.valueOf(price);
    }
}
