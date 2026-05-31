package com.finalSupplementation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;
import java.util.List;

@Embeddable
public class Feedback {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 2000)
    private String comment;

    @Column(nullable = false)
    private Double review;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static Double averageReview(List<Feedback> feedback) {
        if (feedback == null || feedback.isEmpty()) {
            return null;
        }
        return feedback.stream().mapToDouble(Feedback::getReview).average().orElse(0.0);
    }

    public Feedback() {}

    public Feedback(String name, String comment, Double review, Instant createdAt) {
        this.name = name;
        this.comment = comment;
        this.review = review;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Double getReview() {
        return review;
    }

    public void setReview(Double review) {
        this.review = review;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
