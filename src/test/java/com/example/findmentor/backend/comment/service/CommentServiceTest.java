
package com.example.findmentor.backend.comment.service;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.ad.AdRepository;
import com.example.findmentor.backend.comment.Comment;
import com.example.findmentor.backend.comment.dto.CommentResponse;
import com.example.findmentor.backend.comment.dto.CreateCommentRequest;
import com.example.findmentor.backend.comment.repository.CommentRepository;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.notification.NotificationService;
import com.example.findmentor.backend.notification.NotificationType;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    private CommentRepository commentRepository;
    private UserRepository userRepository;
    private AdRepository adRepository;
    private NotificationService notificationService;

    private CommentService commentService;

    private User user;
    private User adOwner;
    private Ad ad;
    private Comment comment;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        commentRepository = mock(CommentRepository.class);
        userRepository = mock(UserRepository.class);
        adRepository = mock(AdRepository.class);
        notificationService = mock(NotificationService.class);

        commentService = new CommentService(
                commentRepository,
                userRepository,
                adRepository,
                notificationService
        );

        user = mock(User.class);
        adOwner = mock(User.class);
        ad = mock(Ad.class);
        comment = mock(Comment.class);

        authentication = new UsernamePasswordAuthenticationToken(
                "marko@example.com",
                "password"
        );

        when(user.getId()).thenReturn(1L);
        when(user.getEmail()).thenReturn("marko@example.com");
        when(user.getFirstName()).thenReturn("Marko");
        when(user.getLastName()).thenReturn("Markovic");

        when(adOwner.getId()).thenReturn(2L);
        when(ad.getUser()).thenReturn(adOwner);

        when(comment.getId()).thenReturn(10L);
        when(comment.getContent()).thenReturn("Great ad");
        when(comment.getUser()).thenReturn(user);
    }

    private CreateCommentRequest createRequest(String content) {
        CreateCommentRequest request = new CreateCommentRequest();
        request.setContent(content);
        return request;
    }

    private Comment createSavedComment() {
        Comment saved = mock(Comment.class);

        when(saved.getId()).thenReturn(10L);
        when(saved.getContent()).thenReturn("Great ad");
        when(saved.getUser()).thenReturn(user);

        return saved;
    }

    @Test
    void createCommentShouldSaveCommentAndSendNotification() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        Comment savedComment = createSavedComment();

        when(commentRepository.save(any(Comment.class)))
                .thenReturn(savedComment);

        CommentResponse response = commentService.createComment(
                1L,
                createRequest("Great ad"),
                authentication
        );

        assertNotNull(response);

        verify(commentRepository).save(any(Comment.class));

        verify(notificationService).createNotification(
                eq(adOwner),
                eq(user),
                eq(NotificationType.COMMENT),
                eq("Marko Markovic commented on your ad")
        );
    }

    @Test
    void createCommentShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.createComment(
                        1L,
                        createRequest("Great ad"),
                        authentication
                )
        );

        verify(commentRepository, never()).save(any());
    }

    @Test
    void createCommentShouldThrowWhenAdNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        when(adRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.createComment(
                        1L,
                        createRequest("Great ad"),
                        authentication
                )
        );

        verify(commentRepository, never()).save(any());
    }

    @Test
    void getCommentsByAdIdShouldReturnComments() {
        when(adRepository.existsById(1L)).thenReturn(true);

        when(commentRepository.findByAdId(1L))
                .thenReturn(List.of(comment));

        List<CommentResponse> result =
                commentService.getCommentsByAdId(1L);

        assertEquals(1, result.size());
        assertEquals("Great ad", result.get(0).getContent());
    }

    @Test
    void getCommentsByAdIdShouldReturnEmptyList() {
        when(adRepository.existsById(1L)).thenReturn(true);

        when(commentRepository.findByAdId(1L))
                .thenReturn(List.of());

        List<CommentResponse> result =
                commentService.getCommentsByAdId(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getCommentsByAdIdShouldThrowWhenAdNotFound() {
        when(adRepository.existsById(1L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.getCommentsByAdId(1L)
        );
    }

    @Test
    void updateCommentShouldUpdateWhenUserIsOwner() {
        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        when(commentRepository.save(comment)).thenReturn(comment);

        CommentResponse response = commentService.updateComment(
                10L,
                createRequest("Updated comment"),
                authentication
        );

        verify(comment).setContent("Updated comment");
        verify(comment).setUpdatedAt(any());

        assertNotNull(response);
    }

    @Test
    void updateCommentShouldAllowAdmin() {
        Authentication adminAuthentication =
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        "password",
                        List.of(() -> "ROLE_ADMIN")
                );

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        when(commentRepository.save(comment)).thenReturn(comment);

        CommentResponse response = commentService.updateComment(
                10L,
                createRequest("Updated by admin"),
                adminAuthentication
        );

        assertNotNull(response);

        verify(comment).setContent("Updated by admin");
    }

    @Test
    void updateCommentShouldThrowWhenUserIsNotOwner() {
        Authentication otherAuthentication =
                new UsernamePasswordAuthenticationToken(
                        "other@example.com",
                        "password"
                );

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                AccessDeniedException.class,
                () -> commentService.updateComment(
                        10L,
                        createRequest("Updated comment"),
                        otherAuthentication
                )
        );

        verify(commentRepository, never()).save(any());
    }

    @Test
    void updateCommentShouldThrowWhenCommentNotFound() {
        when(commentRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.updateComment(
                        10L,
                        createRequest("Updated comment"),
                        authentication
                )
        );
    }

    @Test
    void deleteCommentShouldDeleteWhenUserIsOwner() {
        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        assertDoesNotThrow(
                () -> commentService.deleteComment(10L, authentication)
        );

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentShouldAllowAdmin() {
        Authentication adminAuthentication =
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        "password",
                        List.of(() -> "ROLE_ADMIN")
                );

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        assertDoesNotThrow(
                () -> commentService.deleteComment(
                        10L,
                        adminAuthentication
                )
        );

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentShouldThrowWhenUserIsNotOwner() {
        Authentication otherAuthentication =
                new UsernamePasswordAuthenticationToken(
                        "other@example.com",
                        "password"
                );

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                AccessDeniedException.class,
                () -> commentService.deleteComment(
                        10L,
                        otherAuthentication
                )
        );

        verify(commentRepository, never()).delete(any());
    }

    @Test
    void deleteCommentShouldThrowWhenCommentNotFound() {
        when(commentRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.deleteComment(
                        10L,
                        authentication
                )
        );

        verify(commentRepository, never()).delete(any());
    }
}
