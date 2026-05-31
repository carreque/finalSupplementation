package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.persistence.TrouserRepository;
import com.finalSupplementation.utils.builders.TrouserBuilder;
import com.finalSupplementation.utils.builders.TrouserTOBuilder;
import com.finalSupplementation.utils.dto.TrouserTO;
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
class TrouserControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TrouserRepository trouserRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String NAME_EXAMPLE_ENTITY = "trouser1";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateAndGetTrouser() throws Exception {
        TrouserTO dto = new TrouserTOBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .withReview(5.2)
                .build();

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/trouser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, trouserRepository.count());

        mockMvc.perform(get("/trouser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testGetTrouserById() throws Exception {
        Trouser entity = new TrouserBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .build();

        Trouser saved = trouserRepository.save(entity);

        mockMvc.perform(get("/trouser/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testDeleteTrouser() throws Exception {
        Trouser entity = new TrouserBuilder()
                .withName(NAME_EXAMPLE_ENTITY)
                .build();

        Trouser saved = trouserRepository.save(entity);

        mockMvc.perform(delete("/trouser/{id}", saved.getId()))
                .andExpect(status().isAccepted());

        assertFalse(trouserRepository.existsById(saved.getId()));
    }

    @Test
    void testGetTrouserByIdNotFound() throws Exception {
        mockMvc.perform(get("/trouser/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()); // por tu controller actual
    }
}