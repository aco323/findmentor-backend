package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.ad.dto.CreateAdRequest;
import com.example.findmentor.backend.ad.dto.UpdateAdRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/ads")
@RestController
public class AdController {
    private final AdService adService;
    public AdController(AdService adService){
        this.adService = adService;
    }
    @PostMapping
    public ResponseEntity<AdResponse> createAd(@Valid @RequestBody CreateAdRequest createAdRequest, Authentication authentication){
        AdResponse response = adService.createAd(createAdRequest,authentication);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);


    }
    @GetMapping
    public Page<AdResponse> getAllAds(Pageable pageable){
        Page<AdResponse> response = adService.getAllAds(pageable);
        return response;
    }
    @GetMapping("/{id}")
    public AdResponse getAdById(@PathVariable Long id){
        return adService.getAdById(id);
    }
    @GetMapping("/category/{categoryId}")
    public Page<AdResponse> getAdsByCategoryId(@PathVariable("categoryId") Long categoryId,Pageable pageable){
        return adService.getAdsByCategory(categoryId,pageable);


    }
    @GetMapping("/user/{userId}")
    public Page<AdResponse> getAdsByUser(@PathVariable Long userId,Pageable pageable){
        return adService.getAdsByUser(userId,pageable);

    }
    @PutMapping("/{id}")
    public AdResponse updateAd(@PathVariable Long id,@Valid @RequestBody UpdateAdRequest updateAdRequest, Authentication authentication){
        return adService.updateAd(id,updateAdRequest,authentication);

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(@PathVariable Long id, Authentication authentication){
        adService.deleteAd(id,authentication);
        return ResponseEntity.noContent().build();

    }
    @GetMapping("/search")
    public Page<AdResponse> searchAd(Pageable pageable,@RequestParam String keyword){
        return adService.searchAd(pageable,keyword);
    }

}
