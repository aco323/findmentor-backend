
package com.example.findmentor.backend.review.controller;

import com.example.findmentor.backend.review.dto.CreateReviewRequest;
import com.example.findmentor.backend.review.dto.ReviewResponse;
import com.example.findmentor.backend.review.dto.ReviewSummaryResponse;
import com.example.findmentor.backend.review.dto.UpdateReviewRequest;
import com.example.findmentor.backend.review.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/users/{userId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable Long userId,
            @Valid @RequestBody CreateReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.createReview(userId, request, authentication);
    }

    @GetMapping("/api/users/{userId}/reviews")
    public List<ReviewResponse> getReviews(
            @PathVariable Long userId
    ) {
        return reviewService.getReviewsByRevieweeId(userId);
    }

    @GetMapping("/api/users/{userId}/reviews/summary")
    public ReviewSummaryResponse getReviewSummary(
            @PathVariable Long userId
    ) {
        return reviewService.getReviewSummary(userId);
    }

    @PutMapping("/api/reviews/{reviewId}")
    public ReviewResponse updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.updateReview(reviewId, request, authentication);
    }

    @DeleteMapping("/api/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        reviewService.deleteReview(reviewId, authentication);
    }
}
