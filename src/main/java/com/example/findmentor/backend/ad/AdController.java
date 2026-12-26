
package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.ad.dto.CreateAdRequest;
import com.example.findmentor.backend.ad.dto.UpdateAdRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Ads",
        description = "Endpoints for creating, managing, searching and retrieving mentor ads"
)
@RequestMapping("/api/ads")
@RestController
public class AdController {

    private final AdService adService;

    public AdController(AdService adService) {
        this.adService = adService;
    }

    @Operation(summary = "Create a new ad", description = "Creates a new mentor ad for the authenticated user.")
    @PostMapping
    public ResponseEntity<AdResponse> createAd(
            @Valid @RequestBody CreateAdRequest createAdRequest,
            Authentication authentication) {

        AdResponse response = adService.createAd(createAdRequest, authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(summary = "Get all ads", description = "Returns a paginated list of all available ads.")
    @GetMapping
    public Page<AdResponse> getAllAds(Pageable pageable) {
        return adService.getAllAds(pageable);
    }

    @Operation(summary = "Get ad by ID", description = "Returns details of a specific ad.")
    @GetMapping("/{id}")
    public AdResponse getAdById(@PathVariable Long id) {
        return adService.getAdById(id);
    }

    @Operation(summary = "Get ads by category", description = "Returns paginated ads belonging to a specific category.")
    @GetMapping("/category/{categoryId}")
    public Page<AdResponse> getAdsByCategoryId(
            @PathVariable("categoryId") Long categoryId,
            Pageable pageable) {

        return adService.getAdsByCategory(categoryId, pageable);
    }

    @Operation(summary = "Get ads by user", description = "Returns all ads published by a specific user.")
    @GetMapping("/user/{userId}")
    public Page<AdResponse> getAdsByUser(
            @PathVariable Long userId,
            Pageable pageable) {

        return adService.getAdsByUser(userId, pageable);
    }

    @Operation(summary = "Update an ad", description = "Updates an existing ad. Only its owner or an administrator can perform this operation.")
    @PutMapping("/{id}")
    public AdResponse updateAd(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAdRequest updateAdRequest,
            Authentication authentication) {

        return adService.updateAd(id, updateAdRequest, authentication);
    }

    @Operation(summary = "Delete an ad", description = "Deletes an ad. Only its owner or an administrator can perform this operation.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(
            @PathVariable Long id,
            Authentication authentication) {

        adService.deleteAd(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search ads", description = "Searches ads by keyword in their title and description.")
    @GetMapping("/search")
    public Page<AdResponse> searchAd(
            Pageable pageable,
            @RequestParam String keyword) {

        return adService.searchAd(pageable, keyword);
    }
}
