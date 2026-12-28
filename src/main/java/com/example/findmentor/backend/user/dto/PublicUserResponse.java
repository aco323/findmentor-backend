package com.example.findmentor.backend.user.dto;

import java.time.LocalDateTime;

public record PublicUserResponse(
        Long id,
        String firstName,
        String lastName,
        LocalDateTime createdAt
) {
}