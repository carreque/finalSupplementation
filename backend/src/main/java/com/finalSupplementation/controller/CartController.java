package com.finalSupplementation.controller;

import com.finalSupplementation.services.CartService;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.CartTO;
import com.finalSupplementation.utils.dto.CheckoutResponseTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<CartTO> createCart() {
        CartTO cart = cartService.createCart();
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartTO> getCartById(@PathVariable UUID id) {
        return ResponseEntity.ok(cartService.getCart(id));
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<Void> addItem(@PathVariable UUID cartId, @RequestBody CartItemTO item) {
        cartService.addItem(cartId, item);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{cartId}/items/{cartItemId}")
    public ResponseEntity<Void> updateQuantity(@PathVariable UUID cartId,
                                               @PathVariable UUID cartItemId,
                                               @RequestBody Integer quantity) {
        cartService.updateQuantity(cartId, cartItemId, quantity);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{cartId}/items/{cartItemId}")
    public ResponseEntity<Void> removeItem(@PathVariable UUID cartId, @PathVariable UUID cartItemId) {
        cartService.removeItem(cartId, cartItemId);
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CheckoutResponseTO> deleteCart(@PathVariable UUID id) {
        UUID orderId = cartService.deleteCart(id);
        return ResponseEntity.accepted().body(new CheckoutResponseTO(orderId));
    }
}
