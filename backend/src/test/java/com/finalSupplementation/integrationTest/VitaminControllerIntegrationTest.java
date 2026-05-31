package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.persistence.VitaminRepository;
import com.finalSupplementation.utils.builders.VitaminBuilder;
import com.finalSupplementation.utils.builders.VitaminTOBuilder;
import com.finalSupplementation.utils.dto.VitaminTO;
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

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VitaminControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private VitaminRepository vitaminRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String NAME_EXAMPLE_ENTITY = "vitamin1";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateAndGetVitamin() throws Exception {
        VitaminTO dto = new VitaminTOBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withReview(5.2)
                .withVitamins(List.of("A", "C"))
                .build();

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/vitamin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, vitaminRepository.count());

        mockMvc.perform(get("/vitamin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testGetVitaminById() throws Exception {
        Vitamin entity = new VitaminBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withVitamins(List.of("D"))
                .build();

        Vitamin saved = vitaminRepository.save(entity);

        mockMvc.perform(get("/vitamin/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testDeleteVitamin() throws Exception {
        Vitamin entity = new VitaminBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withVitamins(List.of("B12"))
                .build();

        Vitamin saved = vitaminRepository.save(entity);

        mockMvc.perform(delete("/vitamin/{id}", saved.getId()))
                .andExpect(status().isAccepted());

        assertFalse(vitaminRepository.existsById(saved.getId()));
    }

    @Test
    void testGetVitaminByIdNotFound() throws Exception {
        mockMvc.perform(get("/vitamin/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()); // por tu controller actual
    }
}