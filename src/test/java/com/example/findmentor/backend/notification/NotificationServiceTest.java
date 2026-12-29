
package com.example.findmentor.backend.notification;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.notification.dto.NotificationResponse;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private NotificationService notificationService;

    private User recipient;
    private User actor;

    @BeforeEach
    void setUp() {
        recipient = new User();
        recipient.setId(1L);
        recipient.setFirstName("Marko");
        recipient.setLastName("Markovic");

        actor = new User();
        actor.setId(2L);
        actor.setFirstName("Petar");
        actor.setLastName("Petrovic");


    }

    @Test
    void createNotificationShouldSaveNotification() {
        notificationService.createNotification(
                recipient, actor, NotificationType.MESSAGE, "New message"
        );

        verify(notificationRepository).save(argThat(notification ->
                notification.getRecipient().equals(recipient)
                        && notification.getActor().equals(actor)
                        && notification.getType() == NotificationType.MESSAGE
                        && notification.getContent().equals("New message")
                        && !notification.isRead()
                        && notification.getCreatedAt() != null
        ));
    }

    @Test
    void createNotificationShouldNotSaveWhenRecipientIsNull() {
        notificationService.createNotification(
                null, actor, NotificationType.MESSAGE, "New message"
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void createNotificationShouldNotSaveWhenActorIsNull() {
        notificationService.createNotification(
                recipient, null, NotificationType.MESSAGE, "New message"
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void createNotificationShouldNotSaveWhenRecipientAndActorAreSame() {
        notificationService.createNotification(
                recipient, recipient, NotificationType.MESSAGE, "New message"
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void getMyNotificationsShouldReturnNotifications() {
        Notification notification = createNotification();
        when(authentication.getName()).thenReturn("marko@example.com");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository.findByRecipient_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification));

        List<NotificationResponse> result =
                notificationService.getMyNotifications(authentication);

        assertEquals(1, result.size());
        assertEquals("New message", result.get(0).getContent());
        assertEquals(2L, result.get(0).getActorId());
    }

    @Test
    void getMyNotificationsShouldThrowWhenUserNotFound() {
        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.getMyNotifications(authentication));

        verify(notificationRepository, never())
                .findByRecipient_IdOrderByCreatedAtDesc(any());
    }

    @Test
    void getUnreadNotificationsShouldReturnUnreadNotifications() {
        Notification notification = createNotification();
        when(authentication.getName()).thenReturn("marko@example.com");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository
                .findByRecipient_IdAndIsReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification));

        List<NotificationResponse> result =
                notificationService.getUnreadNotifications(authentication);

        assertEquals(1, result.size());
        assertFalse(result.get(0).isRead());
    }

    @Test
    void getUnreadNotificationsShouldThrowWhenUserNotFound() {
        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.getUnreadNotifications(authentication));
    }

    @Test
    void getUnreadNotificationCountShouldReturnCount() {
        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository.countByRecipient_IdAndIsReadFalse(1L))
                .thenReturn(5L);

        long result =
                notificationService.getUnreadNotificationCount(authentication);

        assertEquals(5L, result);
    }

    @Test
    void getUnreadNotificationCountShouldThrowWhenUserNotFound() {
        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.getUnreadNotificationCount(authentication));
    }

    @Test
    void markAsReadShouldMarkNotificationAsRead() {
        Notification notification = createNotification();
        when(authentication.getName()).thenReturn("marko@example.com");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository.findById(10L))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(10L, authentication);

        assertTrue(notification.isRead());
    }

    @Test
    void markAsReadShouldThrowWhenNotificationNotFound() {
        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.markAsRead(10L, authentication));
    }

    @Test
    void markAsReadShouldThrowWhenNotificationBelongsToAnotherUser() {
        Notification notification = createNotification();
        when(authentication.getName()).thenReturn("marko@example.com");

        User anotherUser = new User();
        anotherUser.setId(99L);
        notification.setRecipient(anotherUser);

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(recipient));

        when(notificationRepository.findById(10L))
                .thenReturn(Optional.of(notification));

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.markAsRead(10L, authentication));

        assertFalse(notification.isRead());
    }

    private Notification createNotification() {
        Notification notification = new Notification();
        notification.setId(10L);
        notification.setRecipient(recipient);
        notification.setActor(actor);
        notification.setType(NotificationType.MESSAGE);
        notification.setContent("New message");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notification;
    }
}
