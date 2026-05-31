package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Cart;
import com.finalSupplementation.model.CartItem;
import com.finalSupplementation.model.Order;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.CartItemRepository;
import com.finalSupplementation.persistence.CartRepository;
import com.finalSupplementation.persistence.OrderRepository;
import com.finalSupplementation.persistence.ProteinRepository;
import com.finalSupplementation.utils.builders.CartBuilder;
import com.finalSupplementation.utils.builders.CartItemBuilder;
import com.finalSupplementation.utils.builders.CartItemTOBuilder;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.enums.ItemType;
import com.finalSupplementation.utils.enums.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProteinRepository proteinRepository;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean
    private SqsClient sqsClient;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        when(sqsClient.sendMessage(any(SendMessageRequest.class))).thenReturn(SendMessageResponse.builder().build());
    }

    @Test
    void testCreateAndGetCart() throws Exception {
        mockMvc.perform(post("/cart")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());

        assertEquals(1, cartRepository.count());
    }

    @Test
    void testGetCartById() throws Exception {
        Cart cart = new CartBuilder().build();
        Cart saved = cartRepository.save(cart);

        mockMvc.perform(get("/cart/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void testGetCartByIdNotFound() throws Exception {
        mockMvc.perform(get("/cart/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testAddItemToCart() throws Exception {
        Cart cart = new CartBuilder().build();
        Cart savedCart = cartRepository.save(cart);

        Protein protein = new ProteinBuilder().withName("protein1").build();
        Protein savedProtein = proteinRepository.save(protein);

        CartItemTO itemTO = new CartItemTOBuilder()
                .withItemId(savedProtein.getId())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(2)
                .build();

        mockMvc.perform(post("/cart/{id}/items", savedCart.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemTO)))
                .andExpect(status().isCreated());

        assertEquals(1, cartItemRepository.count());
    }

    @Test
    void testAddItemWithInvalidProductThrowsNotFound() throws Exception {
        Cart cart = new CartBuilder().build();
        Cart savedCart = cartRepository.save(cart);

        CartItemTO itemTO = new CartItemTOBuilder()
                .withItemId(UUID.randomUUID())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(1)
                .build();

        mockMvc.perform(post("/cart/{id}/items", savedCart.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateItemQuantity() throws Exception {
        Cart cart = new CartBuilder().build();
        Cart savedCart = cartRepository.save(cart);

        Protein protein = new ProteinBuilder().withName("protein1").build();
        Protein savedProtein = proteinRepository.save(protein);

        CartItem cartItem = new CartItemBuilder()
                .withItemId(savedProtein.getId())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(1)
                .withCart(savedCart)
                .build();
        CartItem savedItem = cartItemRepository.save(cartItem);

        mockMvc.perform(put("/cart/{cartId}/items/{itemId}", savedCart.getId(), savedItem.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        CartItem updatedItem = cartItemRepository.findById(savedItem.getId()).orElseThrow();
        assertEquals(5, updatedItem.getQuantity());
    }

    @Test
    void testRemoveItemFromCart() throws Exception {
        Cart cart = new CartBuilder().build();
        Cart savedCart = cartRepository.save(cart);

        Protein protein = new ProteinBuilder().withName("protein1").build();
        Protein savedProtein = proteinRepository.save(protein);

        CartItem cartItem = new CartItemBuilder()
                .withItemId(savedProtein.getId())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(1)
                .withCart(savedCart)
                .build();
        CartItem savedItem = cartItemRepository.save(cartItem);

        mockMvc.perform(delete("/cart/{cartId}/items/{itemId}", savedCart.getId(), savedItem.getId()))
                .andExpect(status().isAccepted());

        assertFalse(cartItemRepository.existsById(savedItem.getId()));
    }

    @Test
    void testDeleteCart() throws Exception {
        Protein protein = proteinRepository.save(new ProteinBuilder().withName("p1").withPrice(19.99).build());

        Cart cart = new CartBuilder().build();
        Cart savedCart = cartRepository.save(cart);

        CartItem cartItem = new CartItemBuilder()
                .withItemId(protein.getId())
                .withItemType(ItemType.PROTEIN)
                .withQuantity(2)
                .withCart(savedCart)
                .build();
        savedCart.getItems().add(cartItem);
        cartRepository.save(savedCart);

        mockMvc.perform(delete("/cart/{id}", savedCart.getId()))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.orderId").exists());

        assertFalse(cartRepository.existsById(savedCart.getId()));

        List<Order> orders = orderRepository.findAll();
        assertEquals(1, orders.size());
        Order order = orders.get(0);
        assertEquals(savedCart.getId(), order.getCartId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(0, new BigDecimal("39.98").compareTo(order.getTotalAmount()));
        assertEquals(1, order.getItems().size());
        assertEquals(protein.getId(), order.getItems().get(0).getItemId());
        assertEquals(2, order.getItems().get(0).getQuantity());
        assertEquals(0, new BigDecimal("19.99").compareTo(order.getItems().get(0).getUnitPrice()));
    }
}
