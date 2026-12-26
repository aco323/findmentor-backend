package com.example.findmentor.backend.notification.dto;

import com.example.findmentor.backend.notification.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponse {

    private Long id;
    private String content;
    private NotificationType type;
    private boolean isRead;
    private LocalDateTime createdAt;

    private Long actorId;
    private String actorFirstName;
    private String actorLastName;

    public NotificationResponse(
            Long id,
            String content,
            NotificationType type,
            boolean isRead,
            LocalDateTime createdAt,
            Long actorId,
            String actorFirstName,
            String actorLastName
    ) {
        this.id = id;
        this.content = content;
        this.type = type;
        this.isRead = isRead;
        this.createdAt = createdAt;
        this.actorId = actorId;
        this.actorFirstName = actorFirstName;
        this.actorLastName = actorLastName;
    }

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public NotificationType getType() {
        return type;
    }

    public boolean isRead() {
        return isRead;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getActorId() {
        return actorId;
    }

    public String getActorFirstName() {
        return actorFirstName;
    }

    public String getActorLastName() {
        return actorLastName;
    }
}