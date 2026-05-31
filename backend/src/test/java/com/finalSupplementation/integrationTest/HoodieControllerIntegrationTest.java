package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.persistence.HoodieRepository;
import com.finalSupplementation.utils.builders.HoodieBuilder;
import com.finalSupplementation.utils.builders.HoodieTOBuilder;
import com.finalSupplementation.utils.dto.HoodieTO;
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
@Transactional  // Para que los cambios a la DB se reviertan después de cada test
class HoodieControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private HoodieRepository hoodieRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String NAME_EXAMPLE_ENTITY = "name1";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateAndGetHoodie() throws Exception {
        HoodieTO dto = new HoodieTOBuilder().withName(NAME_EXAMPLE_ENTITY).withReview(5.2).build();


        String json = objectMapper.writeValueAsString(dto);
        mockMvc.perform(post("/hoodie")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, hoodieRepository.count());

        mockMvc.perform(get("/hoodie"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testGetHoodieById() throws Exception {
        Hoodie entity = new HoodieBuilder().withName(NAME_EXAMPLE_ENTITY).build();
        Hoodie saved = hoodieRepository.save(entity);

        mockMvc.perform(get("/hoodie/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(NAME_EXAMPLE_ENTITY));
    }

    @Test
    void testDeleteHoodie() throws Exception {
        Hoodie entity = new HoodieBuilder().withName(NAME_EXAMPLE_ENTITY).build();
        Hoodie saved = hoodieRepository.save(entity);

        mockMvc.perform(delete("/hoodie/{id}", saved.getId()))
                .andExpect(status().isAccepted());

        assertFalse(hoodieRepository.existsById(saved.getId()));
    }

    @Test
    void testGetHoodieByIdNotFound() throws Exception {
        mockMvc.perform(get("/hoodie/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()); // por tu controller actual
    }
}