
package com.example.findmentor.backend.review.controller;

import com.example.findmentor.backend.review.dto.CreateReviewRequest;
import com.example.findmentor.backend.review.dto.ReviewResponse;
import com.example.findmentor.backend.review.dto.ReviewSummaryResponse;
import com.example.findmentor.backend.review.dto.UpdateReviewRequest;
import com.example.findmentor.backend.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Reviews", description = "Endpoints for creating, managing and retrieving user reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Operation(summary = "Create a review", description = "Creates a review for a specific user.")
    @PostMapping("/api/users/{userId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable Long userId,
            @Valid @RequestBody CreateReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.createReview(userId, request, authentication);
    }

    @Operation(summary = "Get user reviews", description = "Returns all reviews received by a specific user.")
    @GetMapping("/api/users/{userId}/reviews")
    public List<ReviewResponse> getReviews(@PathVariable Long userId) {
        return reviewService.getReviewsByRevieweeId(userId);
    }

    @Operation(summary = "Get review summary", description = "Returns the average rating and review statistics for a user.")
    @GetMapping("/api/users/{userId}/reviews/summary")
    public ReviewSummaryResponse getReviewSummary(@PathVariable Long userId) {
        return reviewService.getReviewSummary(userId);
    }

    @Operation(summary = "Update a review", description = "Updates an existing review. Only its author can perform this operation.")
    @PutMapping("/api/reviews/{reviewId}")
    public ReviewResponse updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.updateReview(reviewId, request, authentication);
    }

    @Operation(summary = "Delete a review", description = "Deletes an existing review. Only its author or an authorized administrator can perform this operation.")
    @DeleteMapping("/api/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        reviewService.deleteReview(reviewId, authentication);
    }
}
