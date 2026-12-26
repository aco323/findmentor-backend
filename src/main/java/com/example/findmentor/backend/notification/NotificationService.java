package com.example.findmentor.backend.notification;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.notification.dto.NotificationResponse;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public void createNotification(
            User recipient,
            User actor,
            NotificationType type,
            String content
    ) {
        if (recipient == null || actor == null) {
            return;
        }

        if (recipient.getId().equals(actor.getId())) {
            return;
        }

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setActor(actor);
        notification.setType(type);
        notification.setContent(content);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(
            Authentication authentication
    ) {
        User currentUser = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));

        return notificationRepository
                .findByRecipient_IdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(
            Authentication authentication
    ) {
        User currentUser = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));

        return notificationRepository
                .findByRecipient_IdAndIsReadFalseOrderByCreatedAtDesc(
                        currentUser.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Authentication authentication) {

        User currentUser = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));

        return notificationRepository.countByRecipient_IdAndIsReadFalse(
                currentUser.getId()
        );
    }
    @Transactional
    public void markAsRead(
            Long notificationId,
            Authentication authentication
    ) {
        User currentUser = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found"
                ));

        if (!notification.getRecipient().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException(
                    "Notification not found"
            );
        }

        notification.setRead(true);
    }


    private NotificationResponse mapToResponse(Notification notification) {

        User actor = notification.getActor();

        return new NotificationResponse(
                notification.getId(),
                notification.getContent(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt(),
                actor != null ? actor.getId() : null,
                actor != null ? actor.getFirstName() : null,
                actor != null ? actor.getLastName() : null
        );
    }
}