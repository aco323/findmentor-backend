package com.example.findmentor.backend.message.dto;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    private Long senderId;
    private String senderFirstName;
    private String senderLastName;
    private Long receiverId;
    private String receiverFirstName;
    private String receiverLastName;

    public MessageResponse(
            Long id,
            String content,
            LocalDateTime createdAt,
            LocalDateTime readAt,
            Long senderId,
            String senderFirstName,
            String senderLastName,
            Long receiverId,
            String receiverFirstName,
            String receiverLastName
    ) {
        this.id = id;
        this.content = content;
        this.createdAt = createdAt;
        this.readAt = readAt;
        this.senderId = senderId;
        this.senderFirstName = senderFirstName;
        this.senderLastName = senderLastName;
        this.receiverId = receiverId;
        this.receiverFirstName = receiverFirstName;
        this.receiverLastName = receiverLastName;
    }

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public Long getSenderId() {
        return senderId;
    }

    public String getSenderFirstName() {
        return senderFirstName;
    }

    public String getSenderLastName() {
        return senderLastName;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public String getReceiverFirstName() {
        return receiverFirstName;
    }

    public String getReceiverLastName() {
        return receiverLastName;
    }
}