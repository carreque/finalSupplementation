package com.finalSupplementation.controller;

import com.finalSupplementation.services.FeedbackService;
import com.finalSupplementation.utils.dto.FeedbackResponseTO;
import com.finalSupplementation.utils.dto.FeedbackTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/items")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<Void> addFeedback(@PathVariable UUID id, @RequestBody FeedbackTO feedback) {
        feedbackService.addFeedback(id, feedback);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<List<FeedbackResponseTO>> getFeedback(@PathVariable UUID id) {
        return ResponseEntity.ok(feedbackService.getFeedbackForItem(id));
    }
}
