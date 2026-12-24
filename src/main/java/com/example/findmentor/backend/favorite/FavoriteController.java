package com.example.findmentor.backend.favorite;

import com.example.findmentor.backend.ad.dto.AdResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{adId}")
    public ResponseEntity<Void> addFavorite(@PathVariable Long adId, Authentication authentication) {

        favoriteService.addFavorite(adId, authentication);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @GetMapping
    public ResponseEntity<Page<AdResponse>> getMyFavorites(Pageable pageable, Authentication authentication) {

        return ResponseEntity.ok(favoriteService.getMyFavorites(pageable, authentication));
    }
    @DeleteMapping("/{adId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable Long adId, Authentication authentication) {

        favoriteService.removeFavorite(adId, authentication);

        return ResponseEntity.noContent().build();
    }
}
