package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.OrderItem;
import com.finalSupplementation.model.Product;
import com.finalSupplementation.persistence.OrderRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.utils.builders.OrderBuilder;
import com.finalSupplementation.utils.builders.OrderItemBuilder;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testGetOrderById() throws Exception {
        Product product = productRepository.save(new ProteinBuilder()
                .withName("Whey Gold Standard")
                .withPrice(19.99)
                .build());

        UUID cartId = UUID.randomUUID();
        Order order = new OrderBuilder()
                .withCartId(cartId)
                .withTotalAmount(new BigDecimal("39.98"))
                .withStatus(OrderStatus.PENDING)
                .withCreatedAt(Instant.now())
                .withItems(new ArrayList<>())
                .build();

        OrderItem item = new OrderItemBuilder()
                .withItemId(product.getId())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(2)
                .withUnitPrice(new BigDecimal("19.99"))
                .withOrder(order)
                .build();
        order.getItems().add(item);

        Order saved = orderRepository.save(order);

        mockMvc.perform(get("/order/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId().toString()))
                .andExpect(jsonPath("$.cartId").value(cartId.toString()))
                .andExpect(jsonPath("$.totalAmount").value(39.98))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].itemType").value("PROTEIN"))
                .andExpect(jsonPath("$.items[0].name").value("Whey Gold Standard"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(19.99));
    }

    @Test
    void testGetOrderByIdNotFound() throws Exception {
        mockMvc.perform(get("/order/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllOrders() throws Exception {
        Order order1 = new OrderBuilder()
                .withCartId(UUID.randomUUID())
                .withTotalAmount(new BigDecimal("39.98"))
                .withStatus(OrderStatus.PENDING)
                .withCreatedAt(Instant.now())
                .withItems(new ArrayList<>())
                .build();
        Order order2 = new OrderBuilder()
                .withCartId(UUID.randomUUID())
                .withTotalAmount(new BigDecimal("104.95"))
                .withStatus(OrderStatus.PROCESSED)
                .withCreatedAt(Instant.now())
                .withItems(new ArrayList<>())
                .build();

        orderRepository.save(order1);
        orderRepository.save(order2);

        mockMvc.perform(get("/order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetAllOrdersReturnsEmptyListWhenNoOrders() throws Exception {
        mockMvc.perform(get("/order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
