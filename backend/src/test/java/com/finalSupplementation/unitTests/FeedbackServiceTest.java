package com.finalSupplementation.unitTests;

import com.finalSupplementation.model.Clothes;
import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.model.Product;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.services.FeedbackService;
import com.finalSupplementation.utils.dto.FeedbackResponseTO;
import com.finalSupplementation.utils.dto.FeedbackTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedbackServiceTest {

    private ProductRepository productRepository;
    private ClothesRepository clothesRepository;
    private FeedbackService service;

    private final UUID itemId = UUID.randomUUID();

    @BeforeEach
    void setup() {
        productRepository = mock(ProductRepository.class);
        clothesRepository = mock(ClothesRepository.class);
        service = new FeedbackService(productRepository, clothesRepository);
    }

    @Test
    void testAddFeedbackAppendsToProductFeedbackList() {
        Protein product = new Protein();
        product.setId(itemId);
        when(productRepository.findById(itemId)).thenReturn(Optional.of(product));

        service.addFeedback(itemId, new FeedbackTO("Alice Smith", "great", 4.5));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        List<Feedback> feedback = captor.getValue().getFeedback();
        assertEquals(1, feedback.size());
        assertEquals("Alice Smith", feedback.get(0).getName());
        assertEquals("great", feedback.get(0).getComment());
        assertEquals(4.5, feedback.get(0).getReview());
        assertNotNull(feedback.get(0).getCreatedAt());
    }

    @Test
    void testAddFeedbackAppendsToClothesWhenItemIsClothes() {
        when(productRepository.findById(itemId)).thenReturn(Optional.empty());
        Hoodie hoodie = new Hoodie();
        hoodie.setId(itemId);
        when(clothesRepository.findById(itemId)).thenReturn(Optional.of(hoodie));

        service.addFeedback(itemId, new FeedbackTO("Bob Jones", "cozy", 4.0));

        ArgumentCaptor<Clothes> captor = ArgumentCaptor.forClass(Clothes.class);
        verify(clothesRepository).save(captor.capture());
        List<Feedback> feedback = captor.getValue().getFeedback();
        assertEquals(1, feedback.size());
        assertEquals("Bob Jones", feedback.get(0).getName());
        verify(productRepository, never()).save(any());
    }

    @Test
    void testAddFeedbackAppendsToExistingList() {
        Protein product = new Protein();
        product.setId(itemId);
        List<Feedback> existing = new ArrayList<>();
        existing.add(new Feedback("Old User", "old", 2.0, Instant.parse("2026-01-01T00:00:00Z")));
        product.setFeedback(existing);

        when(productRepository.findById(itemId)).thenReturn(Optional.of(product));

        service.addFeedback(itemId, new FeedbackTO("New User", "fresh take", 5.0));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        List<Feedback> feedback = captor.getValue().getFeedback();
        assertEquals(2, feedback.size());
    }

    @Test
    void testAddFeedbackReturns404WhenItemDoesNotExist() {
        when(productRepository.findById(itemId)).thenReturn(Optional.empty());
        when(clothesRepository.findById(itemId)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addFeedback(itemId, new FeedbackTO("Alice", "x", 3.0)));
        assertEquals(404, ex.getStatusCode().value());
        verify(productRepository, never()).save(any());
        verify(clothesRepository, never()).save(any());
    }

    @Test
    void testAddFeedbackReturns400WhenNameIsBlank() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addFeedback(itemId, new FeedbackTO("  ", "x", 3.0)));
        assertEquals(400, ex.getStatusCode().value());
        verifyNoInteractions(productRepository, clothesRepository);
    }

    @Test
    void testAddFeedbackReturns400WhenCommentIsBlank() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addFeedback(itemId, new FeedbackTO("Alice", "   ", 3.0)));
        assertEquals(400, ex.getStatusCode().value());
        verifyNoInteractions(productRepository, clothesRepository);
    }

    @Test
    void testAddFeedbackReturns400WhenReviewIsNull() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addFeedback(itemId, new FeedbackTO("Alice", "x", null)));
        assertEquals(400, ex.getStatusCode().value());
        verifyNoInteractions(productRepository, clothesRepository);
    }

    @Test
    void testAddFeedbackReturns400WhenBodyIsNull() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addFeedback(itemId, null));
        assertEquals(400, ex.getStatusCode().value());
        verifyNoInteractions(productRepository, clothesRepository);
    }

    @Test
    void testGetFeedbackForItemReturnsMappedFromProduct() {
        Protein product = new Protein();
        product.setId(itemId);
        Feedback f1 = new Feedback("Alice Smith", "first", 4.0, Instant.parse("2026-05-01T00:00:00Z"));
        product.setFeedback(List.of(f1));

        when(productRepository.findById(itemId)).thenReturn(Optional.of(product));

        List<FeedbackResponseTO> result = service.getFeedbackForItem(itemId);

        assertEquals(1, result.size());
        assertEquals("Alice Smith", result.get(0).name());
        assertEquals("first", result.get(0).comment());
        assertEquals(4.0, result.get(0).review());
        assertEquals(Instant.parse("2026-05-01T00:00:00Z"), result.get(0).createdAt());
    }

    @Test
    void testGetFeedbackForItemFallsBackToClothes() {
        when(productRepository.findById(itemId)).thenReturn(Optional.empty());
        Hoodie hoodie = new Hoodie();
        hoodie.setId(itemId);
        hoodie.setFeedback(List.of(new Feedback("Bob", "nice", 5.0, Instant.now())));
        when(clothesRepository.findById(itemId)).thenReturn(Optional.of(hoodie));

        List<FeedbackResponseTO> result = service.getFeedbackForItem(itemId);

        assertEquals(1, result.size());
        assertEquals("Bob", result.get(0).name());
    }

    @Test
    void testGetFeedbackForItemReturns404WhenItemDoesNotExist() {
        when(productRepository.findById(itemId)).thenReturn(Optional.empty());
        when(clothesRepository.findById(itemId)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.getFeedbackForItem(itemId));
        assertEquals(404, ex.getStatusCode().value());
    }
}
