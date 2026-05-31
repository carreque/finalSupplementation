package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.model.Product;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.utils.builders.OrderBuilder;
import com.finalSupplementation.utils.builders.OrderItemBuilder;
import com.finalSupplementation.utils.builders.OrderItemTOBuilder;
import com.finalSupplementation.utils.builders.OrderTOBuilder;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.dto.OrderItemTO;
import com.finalSupplementation.utils.dto.OrderTO;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.finalSupplementation.utils.mappers.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderMapperTest {

    private OrderMapper mapper;
    private ProductRepository productRepository;
    private ClothesRepository clothesRepository;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        clothesRepository = mock(ClothesRepository.class);
        mapper = new OrderMapper(productRepository, clothesRepository);
    }

    @Test
    void shouldMapDTOToEntityCorrectly() {
        UUID id = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Instant createdAt = Instant.now();
        OrderTO dto = new OrderTOBuilder()
                .withId(id)
                .withCartId(cartId)
                .withTotalAmount(new BigDecimal("99.99"))
                .withStatus(OrderStatus.PENDING)
                .withCreatedAt(createdAt)
                .build();

        Order entity = mapper.mapToEntity(dto);

        assertEquals(id, entity.getId());
        assertEquals(cartId, entity.getCartId());
        assertEquals(0, new BigDecimal("99.99").compareTo(entity.getTotalAmount()));
        assertEquals(OrderStatus.PENDING, entity.getStatus());
        assertEquals(createdAt, entity.getCreatedAt());
    }

    @Test
    void shouldMapEntityToDTOWithItems() {
        UUID id = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        OrderItem item = new OrderItemBuilder()
                .withId(UUID.randomUUID())
                .withItemId(itemId)
                .withItemType(ItemType.PROTEIN)
                .withQuantity(2)
                .withUnitPrice(new BigDecimal("19.99"))
                .build();

        Order entity = new OrderBuilder()
                .withId(id)
                .withCartId(cartId)
                .withTotalAmount(new BigDecimal("39.98"))
                .withStatus(OrderStatus.PROCESSED)
                .withCreatedAt(createdAt)
                .withItems(List.of(item))
                .build();

        Product product = new ProteinBuilder().withName("Whey Gold Standard").build();
        when(productRepository.findById(itemId)).thenReturn(Optional.of(product));

        OrderTO dto = mapper.mapToDTO(entity);

        assertEquals(id, dto.id());
        assertEquals(cartId, dto.cartId());
        assertEquals(0, new BigDecimal("39.98").compareTo(dto.totalAmount()));
        assertEquals(OrderStatus.PROCESSED, dto.status());
        assertEquals(createdAt, dto.createdAt());

        assertEquals(1, dto.items().size());
        OrderItemTO itemDto = dto.items().get(0);
        assertEquals(item.getId(), itemDto.id());
        assertEquals(itemId, itemDto.itemId());
        assertEquals("Whey Gold Standard", itemDto.name());
        assertEquals(ItemType.PROTEIN, itemDto.itemType());
        assertEquals(2, itemDto.quantity());
        assertEquals(0, new BigDecimal("19.99").compareTo(itemDto.unitPrice()));
    }

    @Test
    void shouldMapEntityToDTOWithEmptyItems() {
        Order entity = new OrderBuilder()
                .withId(UUID.randomUUID())
                .withCartId(UUID.randomUUID())
                .withTotalAmount(new BigDecimal("0.00"))
                .withStatus(OrderStatus.PENDING)
                .withCreatedAt(Instant.now())
                .build();

        OrderTO dto = mapper.mapToDTO(entity);

        assertTrue(dto.items().isEmpty());
    }

    @Test
    void shouldMapDTOListToEntityListCorrectly() {
        OrderTO dto1 = new OrderTOBuilder().withId(UUID.randomUUID()).withStatus(OrderStatus.PENDING).build();
        OrderTO dto2 = new OrderTOBuilder().withId(UUID.randomUUID()).withStatus(OrderStatus.PROCESSED).build();

        List<Order> result = mapper.mapListDTOToEntityList(List.of(dto1, dto2));

        assertEquals(2, result.size());
        assertEquals(dto1.id(), result.get(0).getId());
        assertEquals(dto2.id(), result.get(1).getId());
        assertEquals(OrderStatus.PROCESSED, result.get(1).getStatus());
    }

    @Test
    void shouldMapEntityListToDTOListCorrectly() {
        Order entity1 = new OrderBuilder().withId(UUID.randomUUID()).withStatus(OrderStatus.PENDING).build();
        Order entity2 = new OrderBuilder().withId(UUID.randomUUID()).withStatus(OrderStatus.FAILED).build();

        List<OrderTO> result = mapper.mapListEntitiesToDTO(List.of(entity1, entity2));

        assertEquals(2, result.size());
        assertEquals(entity1.getId(), result.get(0).id());
        assertEquals(entity2.getId(), result.get(1).id());
        assertEquals(OrderStatus.FAILED, result.get(1).status());
    }

    @Test
    void shouldNotIncludeItemsBuiltInTOInEntityMapping() {
        // mapToEntity does not persist items because it has no inverse OrderItemTO->OrderItem path
        OrderItemTO itemTO = new OrderItemTOBuilder()
                .withId(UUID.randomUUID())
                .withItemId(UUID.randomUUID())
                .withItemType(ItemType.HOODIE)
                .withQuantity(1)
                .withUnitPrice(new BigDecimal("10.00"))
                .build();
        OrderTO dto = new OrderTOBuilder()
                .withId(UUID.randomUUID())
                .withItems(List.of(itemTO))
                .build();

        Order entity = mapper.mapToEntity(dto);

        assertTrue(entity.getItems().isEmpty());
    }
}
