package com.example.findmentor.backend.block.dto;

import java.time.LocalDateTime;

public class BlockedUserResponse {

    private Long userId;
    private String firstName;
    private String lastName;
    private LocalDateTime blockedAt;

    public BlockedUserResponse(Long userId, String firstName,
                               String lastName, LocalDateTime blockedAt) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.blockedAt = blockedAt;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDateTime getBlockedAt() {
        return blockedAt;
    }


}