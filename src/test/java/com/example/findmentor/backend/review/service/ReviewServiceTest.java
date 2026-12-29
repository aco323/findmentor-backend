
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReview_shouldCreateReviewSuccessfully() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        CreateReviewRequest request = new CreateReviewRequest();
        request.setRating(5);
        request.setContent("Excellent mentor!");

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(reviewee));
        when(reviewRepository.existsByReviewer_IdAndReviewee_Id(1L, 2L))
                .thenReturn(false);
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> {
                    Review review = invocation.getArgument(0);
                    review.setId(10L);
                    return review;
                });

        ReviewResponse result =
                reviewService.createReview(2L, request, authentication);

        assertEquals(10L, result.getId());
        assertEquals(5, result.getRating());
        assertEquals("Excellent mentor!", result.getContent());
        assertEquals(1L, result.getReviewerId());
        assertEquals("Marko", result.getReviewerFirstName());

        verify(reviewRepository).save(any(Review.class));
        verify(notificationService).createNotification(
                eq(reviewee),
                eq(reviewer),
                eq(NotificationType.REVIEW),
                eq("Marko Markovic left you a review")
        );
    }

    @Test
    void createReview_shouldThrowException_whenReviewerDoesNotExist() {
        CreateReviewRequest request = new CreateReviewRequest();

        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.createReview(2L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void createReview_shouldThrowException_whenRevieweeDoesNotExist() {
        CreateReviewRequest request = new CreateReviewRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(createUser(1L, "Marko", "Markovic")));
        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.createReview(2L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReview_shouldThrowException_whenUserReviewsHimself() {
        User user = createUser(1L, "Marko", "Markovic");

        CreateReviewRequest request = new CreateReviewRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                SelfReviewNotAllowedException.class,
                () -> reviewService.createReview(1L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReview_shouldThrowException_whenReviewAlreadyExists() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        CreateReviewRequest request = new CreateReviewRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(reviewee));
        when(reviewRepository.existsByReviewer_IdAndReviewee_Id(1L, 2L))
                .thenReturn(true);

        assertThrows(
                ReviewAlreadyExistsException.class,
                () -> reviewService.createReview(2L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void getReviewsByRevieweeId_shouldReturnReviews() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        Review review = createReview(10L, 5, "Excellent mentor!", reviewer, reviewee);

        when(userRepository.existsById(2L)).thenReturn(true);
        when(reviewRepository.findByReviewee_Id(2L))
                .thenReturn(List.of(review));

        List<ReviewResponse> result =
                reviewService.getReviewsByRevieweeId(2L);

        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getRating());
        assertEquals("Excellent mentor!", result.get(0).getContent());

        verify(reviewRepository).findByReviewee_Id(2L);
    }

    @Test
    void getReviewsByRevieweeId_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.existsById(2L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.getReviewsByRevieweeId(2L)
        );

        verify(reviewRepository, never()).findByReviewee_Id(anyLong());
    }

    @Test
    void getReviewSummary_shouldReturnSummary() {
        when(userRepository.existsById(2L)).thenReturn(true);
        when(reviewRepository.findAverageRatingByRevieweeId(2L))
                .thenReturn(4.567);
        when(reviewRepository.countByReviewee_Id(2L))
                .thenReturn(3L);

        ReviewSummaryResponse result =
                reviewService.getReviewSummary(2L);

        assertEquals(2L, result.getUserId());
        assertEquals(4.57, result.getAverageRating());
        assertEquals(3L, result.getTotalReviews());
    }

    @Test
    void getReviewSummary_shouldReturnZero_whenThereAreNoReviews() {
        when(userRepository.existsById(2L)).thenReturn(true);
        when(reviewRepository.findAverageRatingByRevieweeId(2L))
                .thenReturn(null);
        when(reviewRepository.countByReviewee_Id(2L))
                .thenReturn(0L);

        ReviewSummaryResponse result =
                reviewService.getReviewSummary(2L);

        assertEquals(0.0, result.getAverageRating());
        assertEquals(0L, result.getTotalReviews());
    }

    @Test
    void getReviewSummary_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.existsById(2L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.getReviewSummary(2L)
        );

        verify(reviewRepository, never())
                .findAverageRatingByRevieweeId(anyLong());
    }

    @Test
    void updateReview_shouldUpdateReviewSuccessfully() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        Review review = createReview(
                10L, 3, "Good mentor", reviewer, reviewee
        );

        UpdateReviewRequest request = new UpdateReviewRequest();
        request.setRating(5);
        request.setContent("Excellent mentor!");

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReviewResponse result =
                reviewService.updateReview(10L, request, authentication);

        assertEquals(5, result.getRating());
        assertEquals("Excellent mentor!", result.getContent());

        verify(reviewRepository).save(review);
    }

    @Test
    void updateReview_shouldThrowException_whenUserIsNotOwner() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User anotherUser = createUser(3L, "Nikola", "Nikolic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        Review review = createReview(
                10L, 5, "Excellent mentor", reviewer, reviewee
        );

        UpdateReviewRequest request = new UpdateReviewRequest();

        when(authentication.getName()).thenReturn("nikola@example.com");
        when(userRepository.findByEmailIgnoreCase("nikola@example.com"))
                .thenReturn(Optional.of(anotherUser));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.of(review));

        assertThrows(
                AccessDeniedException.class,
                () -> reviewService.updateReview(10L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void updateReview_shouldThrowException_whenReviewDoesNotExist() {
        User reviewer = createUser(1L, "Marko", "Markovic");

        UpdateReviewRequest request = new UpdateReviewRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.updateReview(10L, request, authentication)
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void deleteReview_shouldDeleteReviewSuccessfully() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        Review review = createReview(
                10L, 5, "Excellent mentor", reviewer, reviewee
        );

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.of(review));

        reviewService.deleteReview(10L, authentication);

        verify(reviewRepository).delete(review);
    }

    @Test
    void deleteReview_shouldThrowException_whenUserIsNotOwner() {
        User reviewer = createUser(1L, "Marko", "Markovic");
        User anotherUser = createUser(3L, "Nikola", "Nikolic");
        User reviewee = createUser(2L, "Petar", "Petrovic");

        Review review = createReview(
                10L, 5, "Excellent mentor", reviewer, reviewee
        );

        when(authentication.getName()).thenReturn("nikola@example.com");
        when(userRepository.findByEmailIgnoreCase("nikola@example.com"))
                .thenReturn(Optional.of(anotherUser));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.of(review));

        assertThrows(
                AccessDeniedException.class,
                () -> reviewService.deleteReview(10L, authentication)
        );

        verify(reviewRepository, never()).delete(any(Review.class));
    }

    @Test
    void deleteReview_shouldThrowException_whenReviewDoesNotExist() {
        User reviewer = createUser(1L, "Marko", "Markovic");

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reviewer));
        when(reviewRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.deleteReview(10L, authentication)
        );

        verify(reviewRepository, never()).delete(any(Review.class));
    }

    private User createUser(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }

    private Review createReview(
            Long id,
            Integer rating,
            String content,
            User reviewer,
            User reviewee
    ) {
        Review review = new Review();
        review.setId(id);
        review.setRating(rating);
        review.setContent(content);
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        return review;
    }
}
