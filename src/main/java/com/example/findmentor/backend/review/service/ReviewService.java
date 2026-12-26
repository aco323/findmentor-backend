package com.example.findmentor.backend.review.service;




import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.common.exception.ReviewAlreadyExistsException;
import com.example.findmentor.backend.common.exception.SelfReviewNotAllowedException;
import com.example.findmentor.backend.notification.NotificationService;
import com.example.findmentor.backend.notification.NotificationType;
import com.example.findmentor.backend.review.Review;
import com.example.findmentor.backend.review.ReviewRepository;
import com.example.findmentor.backend.review.dto.CreateReviewRequest;
import com.example.findmentor.backend.review.dto.ReviewResponse;
import com.example.findmentor.backend.review.dto.ReviewSummaryResponse;
import com.example.findmentor.backend.review.dto.UpdateReviewRequest;
import com.example.findmentor.backend.user.User;

import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReviewResponse createReview(
            Long revieweeId,
            CreateReviewRequest request,
            Authentication authentication
    ) {
        User reviewer = getAuthenticatedUser(authentication);

        User reviewee = userRepository.findById(revieweeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with id " + revieweeId + " not found"
                ));

        if (reviewer.getId().equals(reviewee.getId())) {
            throw new SelfReviewNotAllowedException(
                    "You cannot review yourself"
            );
        }

        if (reviewRepository.existsByReviewer_IdAndReviewee_Id(
                reviewer.getId(), reviewee.getId()
        )) {
            throw new ReviewAlreadyExistsException(
                    "You have already reviewed this user"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Review review = new Review();
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setCreatedAt(now);
        review.setUpdatedAt(now);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);

        Review savedReview = reviewRepository.save(review);

        notificationService.createNotification(
                reviewee,
                reviewer,
                NotificationType.REVIEW,
                reviewer.getFirstName() + " " + reviewer.getLastName()
                        + " left you a review"
        );

        return mapToResponse(savedReview);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRevieweeId(Long revieweeId) {
        if (!userRepository.existsById(revieweeId)) {
            throw new ResourceNotFoundException(
                    "User with id " + revieweeId + " not found"
            );
        }

        return reviewRepository.findByReviewee_Id(revieweeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReviewSummaryResponse getReviewSummary(Long revieweeId) {
        if (!userRepository.existsById(revieweeId)) {
            throw new ResourceNotFoundException(
                    "User with id " + revieweeId + " not found"
            );
        }

        Double averageRating =
                reviewRepository.findAverageRatingByRevieweeId(revieweeId);

        long totalReviews =
                reviewRepository.countByReviewee_Id(revieweeId);

        double average = averageRating == null
                ? 0.0
                : Math.round(averageRating * 100.0) / 100.0;

        return new ReviewSummaryResponse(
                revieweeId,
                average,
                totalReviews
        );
    }

    @Transactional
    public ReviewResponse updateReview(
            Long reviewId,
            UpdateReviewRequest request,
            Authentication authentication
    ) {
        User currentUser = getAuthenticatedUser(authentication);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review with id " + reviewId + " not found"
                ));

        checkPermission(review, currentUser);

        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(
            Long reviewId,
            Authentication authentication
    ) {
        User currentUser = getAuthenticatedUser(authentication);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review with id " + reviewId + " not found"
                ));

        checkPermission(review, currentUser);

        reviewRepository.delete(review);
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));
    }

    private void checkPermission(Review review, User currentUser) {
        if (!review.getReviewer().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this review"
            );
        }
    }

    private ReviewResponse mapToResponse(Review review) {
        User reviewer = review.getReviewer();

        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getContent(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                reviewer.getId(),
                reviewer.getFirstName(),
                reviewer.getLastName()
        );
    }
}

