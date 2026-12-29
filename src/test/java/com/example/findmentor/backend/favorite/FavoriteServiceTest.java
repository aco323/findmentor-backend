
package com.example.findmentor.backend.favorite;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.ad.AdMapper;
import com.example.findmentor.backend.ad.AdRepository;
import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.common.exception.FavoriteAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdRepository adRepository;

    @Mock
    private AdMapper adMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    private Authentication authentication;
    private User user;
    private Ad ad;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken(
                "test@example.com", "password"
        );

        user = mock(User.class);


        ad = mock(Ad.class);

    }

    @Test
    void addFavoriteShouldSaveFavorite() {
        when(user.getId()).thenReturn(1L);
        when(ad.getId()).thenReturn(10L);
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(adRepository.findById(10L)).thenReturn(Optional.of(ad));
        when(favoriteRepository.existsById(new FavoriteId(1L, 10L)))
                .thenReturn(false);

        favoriteService.addFavorite(10L, authentication);

        verify(favoriteRepository).save(any(Favorite.class));
    }

    @Test
    void addFavoriteShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.addFavorite(10L, authentication));

        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void addFavoriteShouldThrowWhenAdNotFound() {
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(adRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.addFavorite(10L, authentication));

        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void addFavoriteShouldThrowWhenFavoriteAlreadyExists() {
        when(user.getId()).thenReturn(1L);
        when(ad.getId()).thenReturn(10L);
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(adRepository.findById(10L)).thenReturn(Optional.of(ad));
        when(favoriteRepository.existsById(new FavoriteId(1L, 10L)))
                .thenReturn(true);

        assertThrows(FavoriteAlreadyExistsException.class,
                () -> favoriteService.addFavorite(10L, authentication));

        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void getMyFavoritesShouldReturnMappedAds() {
        when(user.getId()).thenReturn(1L);

        PageRequest pageable = PageRequest.of(0, 10);

        Favorite favorite = mock(Favorite.class);
        when(favorite.getAd()).thenReturn(ad);

        AdResponse adResponse = mock(AdResponse.class);

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(favoriteRepository.findByUser_Id(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(favorite)));
        when(adMapper.toResponse(ad)).thenReturn(adResponse);

        Page<AdResponse> result =
                favoriteService.getMyFavorites(pageable, authentication);

        assertEquals(1, result.getTotalElements());
        assertSame(adResponse, result.getContent().get(0));
        verify(adMapper).toResponse(ad);
    }

    @Test
    void getMyFavoritesShouldReturnEmptyPage() {
        when(user.getId()).thenReturn(1L);

        PageRequest pageable = PageRequest.of(0, 10);

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(favoriteRepository.findByUser_Id(1L, pageable))
                .thenReturn(Page.empty(pageable));

        Page<AdResponse> result =
                favoriteService.getMyFavorites(pageable, authentication);

        assertTrue(result.isEmpty());
        verifyNoInteractions(adMapper);
    }

    @Test
    void getMyFavoritesShouldThrowWhenUserNotFound() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.getMyFavorites(pageable, authentication));

        verify(favoriteRepository, never()).findByUser_Id(anyLong(), any());
    }

    @Test
    void removeFavoriteShouldDeleteFavorite() {
        when(user.getId()).thenReturn(1L);
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(favoriteRepository.existsById(new FavoriteId(1L, 10L)))
                .thenReturn(true);

        favoriteService.removeFavorite(10L, authentication);

        verify(favoriteRepository).deleteById(new FavoriteId(1L, 10L));
    }

    @Test
    void removeFavoriteShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.removeFavorite(10L, authentication));

        verify(favoriteRepository, never()).deleteById(any());
    }

    @Test
    void removeFavoriteShouldThrowWhenFavoriteDoesNotExist() {
        when(user.getId()).thenReturn(1L);

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(favoriteRepository.existsById(new FavoriteId(1L, 10L)))
                .thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.removeFavorite(10L, authentication));

        verify(favoriteRepository, never()).deleteById(any());
    }
}
