package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.Clothes;
import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.Product;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.OrderRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.services.OrderService;
import com.finalSupplementation.utils.builders.CartBuilder;
import com.finalSupplementation.utils.builders.CartItemBuilder;
import com.finalSupplementation.utils.builders.HoodieBuilder;
import com.finalSupplementation.utils.builders.OrderBuilder;
import com.finalSupplementation.utils.builders.OrderTOBuilder;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.dto.OrderTO;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.finalSupplementation.utils.mappers.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepository orderRepository;
    private OrderMapper orderMapper;
    private ProductRepository productRepository;
    private ClothesRepository clothesRepository;
    private OrderService service;

    @BeforeEach
    void setup() {
        orderRepository = mock(OrderRepository.class);
        orderMapper = mock(OrderMapper.class);
        productRepository = mock(ProductRepository.class);
        clothesRepository = mock(ClothesRepository.class);

        service = new OrderService(orderRepository, orderMapper, productRepository, clothesRepository);
    }

    @Test
    void testGetOrderReturnsDTO() {
        UUID id = UUID.randomUUID();
        Order order = new OrderBuilder().withId(id).build();
        OrderTO dto = new OrderTOBuilder().withId(id).build();

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderMapper.mapToDTO(order)).thenReturn(dto);

        OrderTO result = service.getOrder(id);

        assertEquals(id, result.id());
        verify(orderRepository).findById(id);
        verify(orderMapper).mapToDTO(order);
    }

    @Test
    void testGetOrderNotFoundThrowsException() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.getOrder(id));
    }

    @Test
    void testGetAllOrdersReturnsMappedList() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Order order1 = new OrderBuilder().withId(id1).build();
        Order order2 = new OrderBuilder().withId(id2).build();
        List<Order> orders = List.of(order1, order2);
        List<OrderTO> dtos = List.of(
                new OrderTOBuilder().withId(id1).build(),
                new OrderTOBuilder().withId(id2).build()
        );

        when(orderRepository.findAll()).thenReturn(orders);
        when(orderMapper.mapListEntitiesToDTO(orders)).thenReturn(dtos);

        List<OrderTO> result = service.getAllOrders();

        assertEquals(2, result.size());
        assertEquals(id1, result.get(0).id());
        assertEquals(id2, result.get(1).id());
        verify(orderRepository).findAll();
        verify(orderMapper).mapListEntitiesToDTO(orders);
    }

    @Test
    void testGetAllOrdersReturnsEmptyListWhenNoOrders() {
        when(orderRepository.findAll()).thenReturn(List.of());
        when(orderMapper.mapListEntitiesToDTO(List.of())).thenReturn(List.of());

        List<OrderTO> result = service.getAllOrders();

        assertTrue(result.isEmpty());
        verify(orderRepository).findAll();
    }

    @Test
    void testCreateFromCartBuildsOrderWithProteinUnitPrice() {
        UUID proteinId = UUID.randomUUID();
        Product protein = new ProteinBuilder().withName("whey").withPrice(19.99).build();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(proteinId)
                        .withItemType(ItemType.PROTEIN)
                        .withQuantity(2)
                        .build()))
                .build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.of(protein));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = service.createFromCart(cart);

        assertEquals(OrderStatus.PENDING, result.getStatus());
        assertEquals(cart.getId(), result.getCartId());
        assertNotNull(result.getCreatedAt());
        assertEquals(0, new BigDecimal("39.98").compareTo(result.getTotalAmount()));
        assertEquals(1, result.getItems().size());
        assertEquals(0, new BigDecimal("19.99").compareTo(result.getItems().get(0).getUnitPrice()));
        assertEquals(ItemType.PROTEIN, result.getItems().get(0).getItemType());
        assertSame(result, result.getItems().get(0).getOrder());
    }

    @Test
    void testCreateFromCartResolvesPricesForAllItemTypes() {
        UUID proteinId = UUID.randomUUID();
        UUID vitaminId = UUID.randomUUID();
        UUID hoodieId = UUID.randomUUID();
        UUID tshirtId = UUID.randomUUID();
        UUID trouserId = UUID.randomUUID();

        Product protein = new ProteinBuilder().withPrice(10.0).build();
        Product vitamin = new ProteinBuilder().withPrice(5.5).build();
        Clothes hoodie = new HoodieBuilder().withPrice(40.0).build();
        Clothes tshirt = new HoodieBuilder().withPrice(15.0).build();
        Clothes trouser = new HoodieBuilder().withPrice(30.0).build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.of(protein));
        when(productRepository.findById(vitaminId)).thenReturn(Optional.of(vitamin));
        when(clothesRepository.findById(hoodieId)).thenReturn(Optional.of(hoodie));
        when(clothesRepository.findById(tshirtId)).thenReturn(Optional.of(tshirt));
        when(clothesRepository.findById(trouserId)).thenReturn(Optional.of(trouser));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart cart = new CartBuilder()
                .withItems(List.of(
                        new CartItemBuilder().withItemId(proteinId).withItemType(ItemType.PROTEIN).withQuantity(1).build(),
                        new CartItemBuilder().withItemId(vitaminId).withItemType(ItemType.VITAMIN).withQuantity(2).build(),
                        new CartItemBuilder().withItemId(hoodieId).withItemType(ItemType.HOODIE).withQuantity(1).build(),
                        new CartItemBuilder().withItemId(tshirtId).withItemType(ItemType.TSHIRT).withQuantity(3).build(),
                        new CartItemBuilder().withItemId(trouserId).withItemType(ItemType.TROUSER).withQuantity(1).build()
                ))
                .build();

        Order result = service.createFromCart(cart);

        // 10 + (5.5 * 2) + 40 + (15 * 3) + 30 = 10 + 11 + 40 + 45 + 30 = 136.00
        assertEquals(0, new BigDecimal("136.00").compareTo(result.getTotalAmount()));
        assertEquals(2, result.getTotalAmount().scale());
        verify(productRepository).findById(proteinId);
        verify(productRepository).findById(vitaminId);
        verify(clothesRepository).findById(hoodieId);
        verify(clothesRepository).findById(tshirtId);
        verify(clothesRepository).findById(trouserId);
    }

    @Test
    void testCreateFromCartRoundsTotalHalfUp() {
        UUID proteinId = UUID.randomUUID();
        Product protein = new ProteinBuilder().withPrice(0.155).build();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(proteinId)
                        .withItemType(ItemType.PROTEIN)
                        .withQuantity(1)
                        .build()))
                .build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.of(protein));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = service.createFromCart(cart);

        assertEquals(0, new BigDecimal("0.16").compareTo(result.getTotalAmount()));
    }

    @Test
    void testCreateFromCartWithEmptyCartProducesZeroTotalNoItems() {
        Cart cart = new CartBuilder().build();
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = service.createFromCart(cart);

        assertTrue(result.getItems().isEmpty());
        assertEquals(0, new BigDecimal("0.00").compareTo(result.getTotalAmount()));
        assertEquals(OrderStatus.PENDING, result.getStatus());
    }

    @Test
    void testCreateFromCartThrowsWhenProductMissing() {
        UUID proteinId = UUID.randomUUID();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(proteinId)
                        .withItemType(ItemType.PROTEIN)
                        .withQuantity(1)
                        .build()))
                .build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.createFromCart(cart));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testCreateFromCartThrowsWhenClothesMissing() {
        UUID hoodieId = UUID.randomUUID();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(hoodieId)
                        .withItemType(ItemType.HOODIE)
                        .withQuantity(1)
                        .build()))
                .build();

        when(clothesRepository.findById(hoodieId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.createFromCart(cart));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testCreateFromCartWithExplicitStatusUsesThatStatus() {
        UUID proteinId = UUID.randomUUID();
        Product protein = new ProteinBuilder().withPrice(9.99).build();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(proteinId)
                        .withItemType(ItemType.PROTEIN)
                        .withQuantity(1)
                        .build()))
                .build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.of(protein));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = service.createFromCart(cart, OrderStatus.PROCESSED);

        assertEquals(OrderStatus.PROCESSED, result.getStatus());
    }

    @Test
    void testCreateFromCartPersistsOrder() {
        UUID proteinId = UUID.randomUUID();
        Product protein = new ProteinBuilder().withPrice(9.99).build();
        Cart cart = new CartBuilder()
                .withItems(List.of(new CartItemBuilder()
                        .withItemId(proteinId)
                        .withItemType(ItemType.PROTEIN)
                        .withQuantity(1)
                        .build()))
                .build();

        when(productRepository.findById(proteinId)).thenReturn(Optional.of(protein));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        service.createFromCart(cart);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertEquals(OrderStatus.PENDING, saved.getStatus());
        assertEquals(1, saved.getItems().size());
    }
}
