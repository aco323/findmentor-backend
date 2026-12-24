package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdResponse;
import org.springframework.stereotype.Component;

@Component
public class AdMapper {

    public AdResponse toResponse(Ad ad) {
        return new AdResponse(
                ad.getId(),
                ad.getTitle(),
                ad.getDescription(),
                ad.getPrice(),
                ad.getCreatedAt(),
                ad.getCategory().getId(),
                ad.getCategory().getName(),
                ad.getUser().getId(),
                ad.getUser().getFirstName(),
                ad.getUser().getLastName()
        );
    }
}