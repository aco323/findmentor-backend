package com.example.findmentor.backend.notification;

import com.example.findmentor.backend.notification.dto.NotificationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getMyNotifications(
            Authentication authentication
    ) {
        return notificationService.getMyNotifications(authentication);
    }

    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            Authentication authentication
    ) {
        return notificationService.getUnreadNotifications(authentication);
    }

    @GetMapping("/unread/count")
    public Map<String, Long> getUnreadNotificationCount(
            Authentication authentication
    ) {
        return Map.of(
                "count",
                notificationService.getUnreadNotificationCount(authentication)
        );
    }

    @PutMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication
    ) {
        notificationService.markAsRead(notificationId, authentication);
    }
}