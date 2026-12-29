
package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.ad.dto.CreateAdRequest;
import com.example.findmentor.backend.ad.dto.UpdateAdRequest;
import com.example.findmentor.backend.category.Category;
import com.example.findmentor.backend.category.CategoryRepository;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdServiceTest {

    @Mock
    private AdRepository adRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdMapper adMapper;

    @Mock
    private AdImageService adImageService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AdService adService;


    @Test
    void createAd_shouldCreateAdSuccessfully() {
        CreateAdRequest request = mock(CreateAdRequest.class);

        User user = mock(User.class);
        Category category = mock(Category.class);
        Ad savedAd = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        when(authentication.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmailIgnoreCase("user@example.com"))
                .thenReturn(Optional.of(user));

        when(request.getCategoryId()).thenReturn(1L);
        when(request.getTitle()).thenReturn("Java programming");
        when(request.getDescription()).thenReturn("Java lessons");
        when(request.getPrice()).thenReturn(new BigDecimal("1500"));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(adRepository.save(any(Ad.class))).thenReturn(savedAd);
        when(adMapper.toResponse(savedAd)).thenReturn(response);

        AdResponse result = adService.createAd(request, authentication);

        assertSame(response, result);

        verify(adRepository).save(any(Ad.class));
        verify(adMapper).toResponse(savedAd);
    }


    @Test
    void getAdById_shouldReturnAd_whenAdExists() {
        Long adId = 1L;

        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        when(adRepository.findById(adId))
                .thenReturn(Optional.of(ad));

        when(adMapper.toResponse(ad)).thenReturn(response);

        AdResponse result = adService.getAdById(adId);

        assertSame(response, result);

        verify(adRepository).findById(adId);
        verify(adMapper).toResponse(ad);
    }


    @Test
    void getAdById_shouldThrowException_whenAdDoesNotExist() {
        Long adId = 1L;

        when(adRepository.findById(adId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> adService.getAdById(adId)
        );

        verify(adMapper, never()).toResponse(any());
    }


    @Test
    void getAllAds_shouldReturnAllAds() {
        Pageable pageable = PageRequest.of(0, 10);

        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        Page<Ad> ads = new PageImpl<>(List.of(ad));

        when(adRepository.findAll(pageable)).thenReturn(ads);
        when(adMapper.toResponse(ad)).thenReturn(response);

        Page<AdResponse> result = adService.getAllAds(pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(response, result.getContent().get(0));

        verify(adRepository).findAll(pageable);
    }


    @Test
    void getAdsByCategory_shouldReturnAdsForCategory() {
        Long categoryId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        Category category = mock(Category.class);
        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        Page<Ad> ads = new PageImpl<>(List.of(ad));

        when(adRepository.findByCategoryId(categoryId, pageable))
                .thenReturn(ads);

        when(adMapper.toResponse(ad)).thenReturn(response);

        Page<AdResponse> result =
                adService.getAdsByCategory(categoryId, pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(response, result.getContent().get(0));

        verify(categoryRepository).findById(categoryId);
        verify(adRepository).findByCategoryId(categoryId, pageable);
    }


    @Test
    void getAdsByUser_shouldReturnAdsForUser() {
        Long userId = 10L;
        Pageable pageable = PageRequest.of(0, 10);

        User user = mock(User.class);
        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        Page<Ad> ads = new PageImpl<>(List.of(ad));

        when(adRepository.findByUserId(userId, pageable))
                .thenReturn(ads);

        when(adMapper.toResponse(ad)).thenReturn(response);

        Page<AdResponse> result =
                adService.getAdsByUser(userId, pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(response, result.getContent().get(0));

        verify(userRepository).findById(userId);
        verify(adRepository).findByUserId(userId, pageable);
    }


    @Test
    void updateAd_shouldUpdateAd_whenUserIsOwner() {
        Long adId = 1L;

        UpdateAdRequest request = mock(UpdateAdRequest.class);

        User owner = mock(User.class);
        Category category = mock(Category.class);
        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        when(adRepository.findById(adId))
                .thenReturn(Optional.of(ad));

        when(ad.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(authentication.getAuthorities()).thenReturn(List.of());

        when(userRepository.findByEmailIgnoreCase("owner@example.com"))
                .thenReturn(Optional.of(owner));

        when(request.getCategoryId()).thenReturn(2L);
        when(request.getTitle()).thenReturn("Updated title");
        when(request.getDescription()).thenReturn("Updated description");
        when(request.getPrice()).thenReturn(new BigDecimal("2000"));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));

        when(adRepository.save(ad)).thenReturn(ad);
        when(adMapper.toResponse(ad)).thenReturn(response);

        AdResponse result = adService.updateAd(adId, request, authentication);

        assertSame(response, result);

        verify(ad).setTitle("Updated title");
        verify(ad).setDescription("Updated description");
        verify(ad).setPrice(new BigDecimal("2000"));
        verify(ad).setCategory(category);

        verify(adRepository).save(ad);
    }


    @Test
    void updateAd_shouldThrowAccessDeniedException_whenUserIsNotOwner() {
        Long adId = 1L;

        User owner = mock(User.class);
        User otherUser = mock(User.class);
        Ad ad = mock(Ad.class);

        when(adRepository.findById(adId))
                .thenReturn(Optional.of(ad));

        when(ad.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);
        when(otherUser.getId()).thenReturn(20L);

        when(authentication.getName()).thenReturn("other@example.com");
        when(authentication.getAuthorities()).thenReturn(List.of());

        when(userRepository.findByEmailIgnoreCase("other@example.com"))
                .thenReturn(Optional.of(otherUser));

        assertThrows(
                AccessDeniedException.class,
                () -> adService.updateAd(
                        adId,
                        mock(UpdateAdRequest.class),
                        authentication
                )
        );

        verify(adRepository, never()).save(any(Ad.class));
        verify(categoryRepository, never()).findById(anyLong());
    }


    @Test
    void deleteAd_shouldDeleteAd_whenUserIsOwner() {
        Long adId = 1L;

        User owner = mock(User.class);
        Ad ad = mock(Ad.class);

        when(adRepository.findById(adId))
                .thenReturn(Optional.of(ad));

        when(ad.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(authentication.getAuthorities()).thenReturn(List.of());

        when(userRepository.findByEmailIgnoreCase("owner@example.com"))
                .thenReturn(Optional.of(owner));

        adService.deleteAd(adId, authentication);

        verify(adImageService).deleteImageFilesAfterAdDeletion(adId);
        verify(adRepository).delete(ad);
    }


    @Test
    void deleteAd_shouldThrowAccessDeniedException_whenUserIsNotOwner() {
        Long adId = 1L;

        User owner = mock(User.class);
        User otherUser = mock(User.class);
        Ad ad = mock(Ad.class);

        when(adRepository.findById(adId))
                .thenReturn(Optional.of(ad));

        when(ad.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);
        when(otherUser.getId()).thenReturn(20L);

        when(authentication.getName()).thenReturn("other@example.com");
        when(authentication.getAuthorities()).thenReturn(List.of());

        when(userRepository.findByEmailIgnoreCase("other@example.com"))
                .thenReturn(Optional.of(otherUser));

        assertThrows(
                AccessDeniedException.class,
                () -> adService.deleteAd(adId, authentication)
        );

        verify(adRepository, never()).delete(any(Ad.class));
        verify(adImageService, never())
                .deleteImageFilesAfterAdDeletion(anyLong());
    }


    @Test
    void searchAd_shouldReturnMatchingAds() {
        Pageable pageable = PageRequest.of(0, 10);

        Ad ad = mock(Ad.class);
        AdResponse response = mock(AdResponse.class);

        Page<Ad> ads = new PageImpl<>(List.of(ad));

        when(adRepository.searchAd(pageable, "java"))
                .thenReturn(ads);

        when(adMapper.toResponse(ad)).thenReturn(response);

        Page<AdResponse> result =
                adService.searchAd(pageable, "JAVA");

        assertEquals(1, result.getTotalElements());
        assertSame(response, result.getContent().get(0));

        verify(adRepository).searchAd(pageable, "java");
    }
}
