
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AdRepository adRepository;
    private final NotificationService notificationService;

    public CommentService(
            CommentRepository commentRepository,
            UserRepository userRepository,
            AdRepository adRepository,
            NotificationService notificationService
    ) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.adRepository = adRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CommentResponse createComment(
            Long adId,
            CreateCommentRequest request,
            Authentication authentication
    ) {
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User is not found"
                ));

        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ad with id " + adId + " is not found"
                ));

        LocalDateTime now = LocalDateTime.now();

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        comment.setUser(user);
        comment.setAd(ad);

        Comment savedComment = commentRepository.save(comment);
        notificationService.createNotification(
                ad.getUser(),
                user,
                NotificationType.COMMENT,
                user.getFirstName() + " " + user.getLastName()
                        + " commented on your ad"
        );

        return mapToResponse(savedComment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByAdId(Long adId) {

        if (!adRepository.existsById(adId)) {
            throw new ResourceNotFoundException(
                    "Ad with id " + adId + " is not found"
            );
        }

        return commentRepository.findByAdId(adId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public CommentResponse updateComment(
            Long commentId,
            CreateCommentRequest request,
            Authentication authentication
    ) {
        Comment comment = getCommentById(commentId);

        checkPermission(comment, authentication);

        comment.setContent(request.getContent());
        comment.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(
            Long commentId,
            Authentication authentication
    ) {
        Comment comment = getCommentById(commentId);

        checkPermission(comment, authentication);

        commentRepository.delete(comment);
    }

    private Comment getCommentById(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comment with id " + commentId + " is not found"
                ));
    }

    private void checkPermission(
            Comment comment,
            Authentication authentication
    ) {
        boolean isOwner = comment.getUser().getEmail()
                .equalsIgnoreCase(authentication.getName());

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this comment"
            );
        }
    }

    private CommentResponse mapToResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                comment.getUser().getId(),
                comment.getUser().getFirstName(),
                comment.getUser().getLastName()
        );
    }
}
