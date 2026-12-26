
package com.example.findmentor.backend.notification;

import com.example.findmentor.backend.notification.dto.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Endpoints for retrieving and managing user notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Operation(summary = "Get my notifications", description = "Returns all notifications belonging to the authenticated user.")
    @GetMapping
    public List<NotificationResponse> getMyNotifications(Authentication authentication) {
        return notificationService.getMyNotifications(authentication);
    }

    @Operation(summary = "Get unread notifications", description = "Returns all unread notifications belonging to the authenticated user.")
    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(Authentication authentication) {
        return notificationService.getUnreadNotifications(authentication);
    }

    @Operation(summary = "Get unread notification count", description = "Returns the number of unread notifications.")
    @GetMapping("/unread/count")
    public Map<String, Long> getUnreadNotificationCount(Authentication authentication) {
        return Map.of(
                "count",
                notificationService.getUnreadNotificationCount(authentication)
        );
    }

    @Operation(summary = "Mark notification as read", description = "Marks a specific notification as read.")
    @PutMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication
    ) {
        notificationService.markAsRead(notificationId, authentication);
    }
}
