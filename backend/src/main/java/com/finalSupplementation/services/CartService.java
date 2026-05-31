package com.finalSupplementation.services;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.model.Order;
import com.finalSupplementation.persistence.*;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.CartTO;
import com.finalSupplementation.utils.dto.PaymentMessage;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.finalSupplementation.utils.mappers.CartMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    private final CartMapper cartMapper;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProteinRepository proteinRepository;
    private final VitaminRepository vitaminRepository;
    private final HoodieRepository hoodieRepository;
    private final TShirtRepository tShirtRepository;
    private final TrouserRepository trouserRepository;
    private final PaymentMessageProducer paymentMessageProducer;
    private final OrderService orderService;
    private final boolean localFulfillment;
    private final Counter checkoutCounter;
    private final Counter cartCreatedCounter;

    public CartService(CartMapper cartMapper,
                       CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProteinRepository proteinRepository,
                       VitaminRepository vitaminRepository,
                       HoodieRepository hoodieRepository,
                       TShirtRepository tShirtRepository,
                       TrouserRepository trouserRepository,
                       PaymentMessageProducer paymentMessageProducer,
                       OrderService orderService,
                       @Value("${checkout.local-fulfillment.enabled:false}") boolean localFulfillment,
                       MeterRegistry meterRegistry) {
        this.cartMapper = cartMapper;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.proteinRepository = proteinRepository;
        this.vitaminRepository = vitaminRepository;
        this.hoodieRepository = hoodieRepository;
        this.tShirtRepository = tShirtRepository;
        this.trouserRepository = trouserRepository;
        this.paymentMessageProducer = paymentMessageProducer;
        this.orderService = orderService;
        this.localFulfillment = localFulfillment;
        this.checkoutCounter = Counter.builder("cart.checkout.completed")
                .description("Carts checked out (delete + payment message published)")
                .register(meterRegistry);
        this.cartCreatedCounter = Counter.builder("cart.created")
                .description("Carts created")
                .register(meterRegistry);
    }

    public CartTO createCart() {
        try {
            Cart cart = new Cart();
            Cart saved = cartRepository.save(cart);
            cartCreatedCounter.increment();
            return cartMapper.mapToDTO(saved);
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error creating cart", ex);
        }
    }

    public CartTO getCart(UUID id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        return cartMapper.mapToDTO(cart);
    }

    public void addItem(UUID cartId, CartItemTO itemTO) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));

        boolean productExists = switch (itemTO.itemType()) {
            case PROTEIN -> proteinRepository.existsById(itemTO.itemId());
            case VITAMIN -> vitaminRepository.existsById(itemTO.itemId());
            case HOODIE -> hoodieRepository.existsById(itemTO.itemId());
            case TSHIRT -> tShirtRepository.existsById(itemTO.itemId());
            case TROUSER -> trouserRepository.existsById(itemTO.itemId());
        };

        if (!productExists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        CartItem cartItem = new CartItem();
        cartItem.setItemId(itemTO.itemId());
        cartItem.setItemType(itemTO.itemType());
        cartItem.setQuantity(itemTO.quantity());
        cartItem.setCart(cart);

        cartItemRepository.save(cartItem);
    }

    public void updateQuantity(UUID cartId, UUID cartItemId, Integer quantity) {
        if (!cartRepository.existsById(cartId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found");
        }
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
    }

    public void removeItem(UUID cartId, UUID cartItemId) {
        if (!cartRepository.existsById(cartId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found");
        }
        if (!cartItemRepository.existsById(cartItemId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        cartItemRepository.deleteById(cartItemId);
    }

    public UUID deleteCart(UUID id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));

        if (localFulfillment) {
            // Local execution: skip the payment lambda/SQS round-trip and settle the order immediately.
            Order order = orderService.createFromCart(cart, OrderStatus.PROCESSED);
            cartRepository.deleteById(id);
            checkoutCounter.increment();
            return order.getId();
        }

        Order order = orderService.createFromCart(cart);

        List<CartItemTO> items = cartMapper.mapToDTO(cart).items();
        PaymentMessage message = new PaymentMessage(order.getId(), id, items, Instant.now());
        paymentMessageProducer.publish(message);

        cartRepository.deleteById(id);
        checkoutCounter.increment();
        return order.getId();
    }
}
