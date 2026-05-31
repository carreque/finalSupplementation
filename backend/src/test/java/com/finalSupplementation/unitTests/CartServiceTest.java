package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.model.Order;
import com.finalSupplementation.persistence.*;
import com.finalSupplementation.services.CartService;
import com.finalSupplementation.services.OrderService;
import com.finalSupplementation.services.PaymentMessageProducer;
import com.finalSupplementation.utils.builders.CartBuilder;
import com.finalSupplementation.utils.builders.CartItemBuilder;
import com.finalSupplementation.utils.builders.CartItemTOBuilder;
import com.finalSupplementation.utils.builders.CartTOBuilder;
import com.finalSupplementation.utils.builders.OrderBuilder;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.CartTO;
import com.finalSupplementation.utils.dto.PaymentMessage;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.finalSupplementation.utils.mappers.CartMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    private CartMapper cartMapper;
    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private ProteinRepository proteinRepository;
    private HoodieRepository hoodieRepository;
    private PaymentMessageProducer paymentMessageProducer;
    private OrderService orderService;
    private CartService service;

    @BeforeEach
    void setup() {
        cartMapper = mock(CartMapper.class);
        cartRepository = mock(CartRepository.class);
        cartItemRepository = mock(CartItemRepository.class);
        proteinRepository = mock(ProteinRepository.class);
        VitaminRepository vitaminRepository = mock(VitaminRepository.class);
        hoodieRepository = mock(HoodieRepository.class);
        TShirtRepository tShirtRepository = mock(TShirtRepository.class);
        TrouserRepository trouserRepository = mock(TrouserRepository.class);
        paymentMessageProducer = mock(PaymentMessageProducer.class);
        orderService = mock(OrderService.class);

        service = new CartService(cartMapper, cartRepository, cartItemRepository,
                proteinRepository, vitaminRepository, hoodieRepository, tShirtRepository,
                trouserRepository, paymentMessageProducer, orderService, false, new SimpleMeterRegistry());
    }

    private CartService localFulfillmentService() {
        return new CartService(cartMapper, cartRepository, cartItemRepository,
                proteinRepository, mock(VitaminRepository.class), hoodieRepository, mock(TShirtRepository.class),
                mock(TrouserRepository.class), paymentMessageProducer, orderService, true, new SimpleMeterRegistry());
    }

    @Test
    void testCreateCartCallsRepositorySave() {
        Cart savedCart = new CartBuilder().build();
        CartTO dto = new CartTOBuilder().build();

        when(cartRepository.save(any(Cart.class))).thenReturn(savedCart);
        when(cartMapper.mapToDTO(savedCart)).thenReturn(dto);

        CartTO result = service.createCart();

        assertNotNull(result);
        verify(cartRepository).save(any(Cart.class));
        verify(cartMapper).mapToDTO(savedCart);
    }

    @Test
    void testCreateCartHandlesDataAccessException() {
        when(cartRepository.save(any(Cart.class))).thenThrow(new DataAccessException("DB error") {});

        assertThrows(ResponseStatusException.class, () -> service.createCart());
    }

    @Test
    void testGetCartReturnsDTO() {
        UUID id = UUID.randomUUID();
        Cart cart = new CartBuilder().build();
        CartTO dto = new CartTOBuilder().build();

        when(cartRepository.findById(id)).thenReturn(Optional.of(cart));
        when(cartMapper.mapToDTO(cart)).thenReturn(dto);

        CartTO result = service.getCart(id);

        assertNotNull(result);
        verify(cartRepository).findById(id);
        verify(cartMapper).mapToDTO(cart);
    }

    @Test
    void testGetCartNotFoundThrowsException() {
        UUID id = UUID.randomUUID();

        when(cartRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.getCart(id));
    }

    @Test
    void testAddItemValidatesProductExists() {
        UUID cartId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        Cart cart = new CartBuilder().build();
        CartItemTO itemTO = new CartItemTOBuilder()
                .withItemId(itemId)
                .withItemType(ItemType.PROTEIN)
                .withQuantity(2)
                .build();

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
        when(proteinRepository.existsById(itemId)).thenReturn(true);

        service.addItem(cartId, itemTO);

        verify(proteinRepository).existsById(itemId);
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void testAddItemNonExistingProductThrowsException() {
        UUID cartId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        Cart cart = new CartBuilder().build();
        CartItemTO itemTO = new CartItemTOBuilder()
                .withItemId(itemId)
                .withItemType(ItemType.HOODIE)
                .withQuantity(1)
                .build();

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
        when(hoodieRepository.existsById(itemId)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.addItem(cartId, itemTO));
    }

    @Test
    void testUpdateQuantityCallsRepositorySave() {
        UUID cartId = UUID.randomUUID();
        UUID cartItemId = UUID.randomUUID();

        CartItem cartItem = new CartItemBuilder().withQuantity(1).build();

        when(cartRepository.existsById(cartId)).thenReturn(true);
        when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.of(cartItem));

        service.updateQuantity(cartId, cartItemId, 5);

        assertEquals(5, cartItem.getQuantity());
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void testUpdateQuantityNotFoundThrowsException() {
        UUID cartId = UUID.randomUUID();
        UUID cartItemId = UUID.randomUUID();

        when(cartRepository.existsById(cartId)).thenReturn(true);
        when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.updateQuantity(cartId, cartItemId, 5));
    }

    @Test
    void testRemoveItemCallsDeleteById() {
        UUID cartId = UUID.randomUUID();
        UUID cartItemId = UUID.randomUUID();

        when(cartRepository.existsById(cartId)).thenReturn(true);
        when(cartItemRepository.existsById(cartItemId)).thenReturn(true);

        service.removeItem(cartId, cartItemId);

        verify(cartItemRepository).deleteById(cartItemId);
    }

    @Test
    void testRemoveItemNotFoundThrowsException() {
        UUID cartId = UUID.randomUUID();
        UUID cartItemId = UUID.randomUUID();

        when(cartRepository.existsById(cartId)).thenReturn(true);
        when(cartItemRepository.existsById(cartItemId)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.removeItem(cartId, cartItemId));
    }

    @Test
    void testDeleteCartCreatesOrderPublishesMessageAndDeletesCart() {
        UUID id = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Cart cart = new CartBuilder().build();
        CartTO cartTO = new CartTOBuilder().withId(id).build();
        Order order = new OrderBuilder().withId(orderId).withCartId(id).build();

        when(cartRepository.findById(id)).thenReturn(Optional.of(cart));
        when(orderService.createFromCart(cart)).thenReturn(order);
        when(cartMapper.mapToDTO(cart)).thenReturn(cartTO);
        doNothing().when(paymentMessageProducer).publish(any(PaymentMessage.class));

        UUID returnedOrderId = service.deleteCart(id);

        assertEquals(orderId, returnedOrderId);
        verify(orderService).createFromCart(cart);
        ArgumentCaptor<PaymentMessage> captor = ArgumentCaptor.forClass(PaymentMessage.class);
        verify(paymentMessageProducer).publish(captor.capture());
        assertEquals(orderId, captor.getValue().orderId());
        assertEquals(id, captor.getValue().cartId());
        verify(cartRepository).deleteById(id);
    }

    @Test
    void testDeleteCartNotFoundThrowsException() {
        UUID id = UUID.randomUUID();

        when(cartRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.deleteCart(id));
        verify(orderService, never()).createFromCart(any());
        verify(paymentMessageProducer, never()).publish(any());
    }

    @Test
    void testDeleteCartLocallySettlesOrderAsProcessedWithoutPublishing() {
        UUID id = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Cart cart = new CartBuilder().build();
        Order order = new OrderBuilder().withId(orderId).withCartId(id).build();

        when(cartRepository.findById(id)).thenReturn(Optional.of(cart));
        when(orderService.createFromCart(cart, OrderStatus.PROCESSED)).thenReturn(order);

        UUID returnedOrderId = localFulfillmentService().deleteCart(id);

        assertEquals(orderId, returnedOrderId);
        verify(orderService).createFromCart(cart, OrderStatus.PROCESSED);
        verify(paymentMessageProducer, never()).publish(any());
        verify(cartRepository).deleteById(id);
    }

    @Test
    void testDeleteCartLocallyNotFoundThrowsException() {
        UUID id = UUID.randomUUID();

        when(cartRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> localFulfillmentService().deleteCart(id));
        verify(orderService, never()).createFromCart(any(), any());
        verify(paymentMessageProducer, never()).publish(any());
    }

    @Test
    void testDeleteCartDoesNotDeleteWhenPublishFails() {
        UUID id = UUID.randomUUID();
        Cart cart = new CartBuilder().build();
        CartTO cartTO = new CartTOBuilder().withId(id).build();
        Order order = new OrderBuilder().withId(UUID.randomUUID()).withCartId(id).build();

        when(cartRepository.findById(id)).thenReturn(Optional.of(cart));
        when(orderService.createFromCart(cart)).thenReturn(order);
        when(cartMapper.mapToDTO(cart)).thenReturn(cartTO);
        doThrow(new RuntimeException("SQS failure")).when(paymentMessageProducer).publish(any(PaymentMessage.class));

        assertThrows(RuntimeException.class, () -> service.deleteCart(id));
        verify(cartRepository, never()).deleteById(any());
    }
}
