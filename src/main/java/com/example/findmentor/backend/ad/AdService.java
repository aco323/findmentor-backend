package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.ad.dto.CreateAdRequest;
import com.example.findmentor.backend.ad.dto.UpdateAdRequest;
import com.example.findmentor.backend.category.Category;
import com.example.findmentor.backend.category.CategoryRepository;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;

@Service
public class AdService {
    private final AdRepository adRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final AdImageService adImageService;

    public AdService(AdRepository adRepository, CategoryRepository categoryRepository, UserRepository userRepository,AdMapper adMapper, AdImageService adImageService) {
        this.adImageService = adImageService;
        this.adRepository = adRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.adMapper = adMapper;
    }
    @Transactional
    public AdResponse createAd(CreateAdRequest createAdRequest, Authentication authentication) {
        User user = userRepository.findByEmailIgnoreCase(authentication.getName()).orElseThrow(() -> new ResourceNotFoundException(
                "User with this email" + authentication.getName() + " doesn't exists"
        ));
        Category category = categoryRepository.findById(createAdRequest.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException(
                "Category doesn't exists."
        ));
        Ad ad = new Ad(createAdRequest.getTitle(), createAdRequest.getDescription(), createAdRequest.getPrice(), user, category, LocalDateTime.now());
        Ad savedAd = adRepository.save(ad);
        return adMapper.toResponse(savedAd);
    }
    @Transactional(readOnly = true)
    public AdResponse getAdById(Long id){
        Ad ad = adRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ad doesn't exists"));
        return adMapper.toResponse(ad);
    }
    @Transactional(readOnly = true)
    public Page<AdResponse> getAllAds(Pageable pageable){
        Page<Ad> ad = adRepository.findAll(pageable);
        return ad.map(adMapper::toResponse);
    }
    @Transactional(readOnly = true)
    public Page<AdResponse> getAdsByCategory(Long categoryId, Pageable pageable) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        Page<Ad> ads = adRepository.findByCategoryId(categoryId, pageable);

        return ads.map(adMapper::toResponse);
    }
    @Transactional(readOnly = true)
    public Page<AdResponse> getAdsByUser(Long userId, Pageable pageable) {

        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId
                ));

        Page<Ad> ads = adRepository.findByUserId(userId, pageable);

        return ads.map(adMapper::toResponse);
    }
    @Transactional
    public AdResponse updateAd(Long adId, UpdateAdRequest request, Authentication authentication) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad is not found"));

        checkAdOwnership(ad, authentication);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + request.getCategoryId()
                ));

        ad.setTitle(request.getTitle());
        ad.setDescription(request.getDescription());
        ad.setPrice(request.getPrice());
        ad.setCategory(category);

        Ad updatedAd = adRepository.save(ad);

        return adMapper.toResponse(updatedAd);
    }
    @Transactional
    public void deleteAd(Long adId, Authentication authentication) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad is not found"));

        checkAdOwnership(ad, authentication);

        adImageService.deleteImageFilesAfterAdDeletion(adId);

        adRepository.delete(ad);
    }
    @Transactional(readOnly = true)
    public Page<AdResponse> searchAd(Pageable pageable, String keyword){
        keyword = keyword.toLowerCase();
        Page<Ad> ads = adRepository.searchAd(pageable,keyword);
        return ads.map(adMapper::toResponse);
    }




    private void checkAdOwnership(Ad ad, Authentication authentication) {
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with this email " + authentication.getName() + " doesn't exists"
                ));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = ad.getUser().getId().equals(user.getId());

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You are not allowed to perform this action");
        }
    }
}
