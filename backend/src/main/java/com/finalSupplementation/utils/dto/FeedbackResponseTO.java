package com.finalSupplementation.utils.dto;

import java.time.Instant;

public record FeedbackResponseTO(
        String name,
        String comment,
        Double review,
        Instant createdAt
) {
}
