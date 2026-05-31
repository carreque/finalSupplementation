package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.ProteinRepository;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.builders.ProteinTOBuilder;
import com.finalSupplementation.utils.dto.ProteinTO;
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
class ProteinControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProteinRepository proteinRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String NAME_EXAMPLE_ENTITY = "protein1";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateAndGetProtein() throws Exception {
        ProteinTO dto = new ProteinTOBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withReview(5.2)
                .build();

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/protein")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, proteinRepository.count());

        mockMvc.perform(get("/protein"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testGetProteinById() throws Exception {
        Protein entity = new ProteinBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .build();

        Protein saved = proteinRepository.save(entity);

        mockMvc.perform(get("/protein/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testDeleteProtein() throws Exception {
        Protein entity = new ProteinBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .build();

        Protein saved = proteinRepository.save(entity);

        mockMvc.perform(delete("/protein/{id}", saved.getId()))
                .andExpect(status().isAccepted());

        assertFalse(proteinRepository.existsById(saved.getId()));
    }

    @Test
    void testGetProteinByIdNotFound() throws Exception {
        mockMvc.perform(get("/protein/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()); // por tu controller actual
    }
}