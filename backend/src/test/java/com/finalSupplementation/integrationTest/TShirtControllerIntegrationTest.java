package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.persistence.TShirtRepository;
import com.finalSupplementation.utils.builders.TShirtBuilder;
import com.finalSupplementation.utils.builders.TShirtTOBuilder;
import com.finalSupplementation.utils.dto.TShirtTO;
import com.finalSupplementation.utils.enums.Collar;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TShirtControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TShirtRepository tshirtRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String NAME_EXAMPLE_ENTITY = "tshirt1";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateAndGetTShirt() throws Exception {
        TShirtTO dto = new TShirtTOBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withReview(5.2)
                .withCollar(Collar.SHORT)
                .build();

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/tshirt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, tshirtRepository.count());

        mockMvc.perform(get("/tshirt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testGetTShirtById() throws Exception {
        TShirt entity = new TShirtBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withCollar(Collar.SHORT)
                .build();

        TShirt saved = tshirtRepository.save(entity);

        mockMvc.perform(get("/tshirt/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testDeleteTShirt() throws Exception {
        TShirt entity = new TShirtBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withCollar(Collar.TURTLENECK)
                .build();

        TShirt saved = tshirtRepository.save(entity);

        mockMvc.perform(delete("/tshirt/{id}", saved.getId()))
                .andExpect(status().isAccepted());

        assertFalse(tshirtRepository.existsById(saved.getId()));
    }

    @Test
    void testGetTShirtByIdNotFound() throws Exception {
        mockMvc.perform(get("/tshirt/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}