package com.finalSupplementation.integrationTest;

import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.HoodieRepository;
import com.finalSupplementation.persistence.ProteinRepository;
import com.finalSupplementation.utils.builders.HoodieBuilder;
import com.finalSupplementation.utils.builders.ProteinBuilder;
import com.finalSupplementation.utils.dto.FeedbackTO;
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

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FeedbackControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProteinRepository proteinRepository;

    @Autowired
    private HoodieRepository hoodieRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testAddFeedbackToProduct() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Alice Smith", "great", 4.5))))
                .andExpect(status().isCreated());

        assertEquals(1, proteinRepository.findById(saved.getId()).orElseThrow().getFeedback().size());
    }

    @Test
    void testAddFeedbackToClothes() throws Exception {
        Hoodie saved = hoodieRepository.save(new HoodieBuilder().withName("black hoodie").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Bob Jones", "fits well", 4.0))))
                .andExpect(status().isCreated());

        assertEquals(1, hoodieRepository.findById(saved.getId()).orElseThrow().getFeedback().size());
    }

    @Test
    void testMultipleFeedbacksFromSameNameAreAppended() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Carla Lee", "first take", 3.0))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Carla Lee", "second take", 5.0))))
                .andExpect(status().isCreated());

        assertEquals(2, proteinRepository.findById(saved.getId()).orElseThrow().getFeedback().size());
    }

    @Test
    void testTwoDifferentPeopleLeaveFeedback() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Alice", "ok", 3.0))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Bob", "awesome", 5.0))))
                .andExpect(status().isCreated());

        assertEquals(2, proteinRepository.findById(saved.getId()).orElseThrow().getFeedback().size());
    }

    @Test
    void testGetFeedbackForItem() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new FeedbackTO("Alice", "ok", 3.0))));
        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new FeedbackTO("Bob", "awesome", 5.0))));

        mockMvc.perform(get("/items/{id}/feedback", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name").value(containsInAnyOrder("Alice", "Bob")));
    }

    @Test
    void testItemGETExposesComputedAverageReview() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());

        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new FeedbackTO("Alice", "ok", 3.0))));
        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new FeedbackTO("Bob", "awesome", 5.0))));

        mockMvc.perform(get("/protein/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.review").value(4.0));
    }

    @Test
    void testAddFeedbackReturns404WhenItemUnknown() throws Exception {
        mockMvc.perform(post("/items/{id}/feedback", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Alice", "x", 4.0))))
                .andExpect(status().isNotFound());
    }

    @Test
    void testAddFeedbackReturns400ForBlankComment() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());
        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("Alice", "  ", 4.0))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAddFeedbackReturns400ForBlankName() throws Exception {
        Protein saved = proteinRepository.save(new ProteinBuilder().withName("whey").build());
        mockMvc.perform(post("/items/{id}/feedback", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FeedbackTO("  ", "comment", 4.0))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetFeedbackForUnknownItemReturns404() throws Exception {
        mockMvc.perform(get("/items/{id}/feedback", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
