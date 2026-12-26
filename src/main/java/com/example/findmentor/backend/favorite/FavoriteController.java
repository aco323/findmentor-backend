
package com.example.findmentor.backend.favorite;

import com.example.findmentor.backend.ad.dto.AdResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
@Tag(name = "Favorites", description = "Endpoints for managing favorite ads")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @Operation(summary = "Add ad to favorites", description = "Adds a specific ad to the authenticated user's favorites.")
    @PostMapping("/{adId}")
    public ResponseEntity<Void> addFavorite(
            @PathVariable Long adId,
            Authentication authentication
    ) {
        favoriteService.addFavorite(adId, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Get my favorite ads", description = "Returns a paginated list of ads saved by the authenticated user.")
    @GetMapping
    public ResponseEntity<Page<AdResponse>> getMyFavorites(
            Pageable pageable,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                favoriteService.getMyFavorites(pageable, authentication)
        );
    }

    @Operation(summary = "Remove ad from favorites", description = "Removes a specific ad from the authenticated user's favorites.")
    @DeleteMapping("/{adId}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable Long adId,
            Authentication authentication
    ) {
        favoriteService.removeFavorite(adId, authentication);
        return ResponseEntity.noContent().build();
    }
}
