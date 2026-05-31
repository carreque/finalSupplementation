package com.finalSupplementation.services;

import com.finalSupplementation.model.Clothes;
import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Product;
import com.finalSupplementation.persistence.ClothesRepository;
import com.finalSupplementation.persistence.ProductRepository;
import com.finalSupplementation.utils.dto.FeedbackResponseTO;
import com.finalSupplementation.utils.dto.FeedbackTO;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FeedbackService {

    private final ProductRepository productRepository;
    private final ClothesRepository clothesRepository;

    public FeedbackService(ProductRepository productRepository,
                           ClothesRepository clothesRepository) {
        this.productRepository = productRepository;
        this.clothesRepository = clothesRepository;
    }

    public void addFeedback(UUID itemId, FeedbackTO dto) {
        validate(dto);

        Feedback feedback = new Feedback(dto.name(), dto.comment(), dto.review(), Instant.now());

        Optional<Product> productOpt = productRepository.findById(itemId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.getFeedback().add(feedback);
            try {
                productRepository.save(product);
            } catch (DataAccessException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error saving feedback", ex);
            }
            return;
        }

        Optional<Clothes> clothesOpt = clothesRepository.findById(itemId);
        if (clothesOpt.isPresent()) {
            Clothes clothes = clothesOpt.get();
            clothes.getFeedback().add(feedback);
            try {
                clothesRepository.save(clothes);
            } catch (DataAccessException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error saving feedback", ex);
            }
            return;
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
    }

    public List<FeedbackResponseTO> getFeedbackForItem(UUID itemId) {
        List<Feedback> feedbackList = productRepository.findById(itemId)
                .map(Product::getFeedback)
                .or(() -> clothesRepository.findById(itemId).map(Clothes::getFeedback))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        return feedbackList.stream()
                .map(f -> new FeedbackResponseTO(
                        f.getName(),
                        f.getComment(),
                        f.getReview(),
                        f.getCreatedAt()))
                .toList();
    }

    private void validate(FeedbackTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Feedback body is required");
        }
        if (dto.name() == null || dto.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must not be empty");
        }
        if (dto.comment() == null || dto.comment().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment must not be empty");
        }
        if (dto.review() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review must not be null");
        }
    }
}
