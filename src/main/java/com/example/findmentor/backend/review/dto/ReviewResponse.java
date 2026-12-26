package com.example.findmentor.backend.review.dto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long id;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long reviewerId;
    private String reviewerFirstName;
    private String reviewerLastName;

    public ReviewResponse(
            Long id,
            Integer rating,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long reviewerId,
            String reviewerFirstName,
            String reviewerLastName
    ) {
        this.id = id;
        this.rating = rating;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.reviewerId = reviewerId;
        this.reviewerFirstName = reviewerFirstName;
        this.reviewerLastName = reviewerLastName;
    }

    public Long getId() {
        return id;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public String getReviewerFirstName() {
        return reviewerFirstName;
    }

    public String getReviewerLastName() {
        return reviewerLastName;
    }
}