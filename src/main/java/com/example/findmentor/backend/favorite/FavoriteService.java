package com.example.findmentor.backend.favorite;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.ad.AdMapper;
import com.example.findmentor.backend.ad.AdRepository;
import com.example.findmentor.backend.ad.dto.AdResponse;
import com.example.findmentor.backend.common.exception.FavoriteAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final AdRepository adRepository;
    private final AdMapper adMapper;

    public FavoriteService(FavoriteRepository favoriteRepository, UserRepository userRepository, AdRepository adRepository, AdMapper adMapper) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.adRepository = adRepository;
        this.adMapper = adMapper;
    }
    @Transactional
    public void addFavorite(Long adId, Authentication authentication) {

        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with email " + authentication.getName() + " doesn't exist"
                ));

        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ad with ID " + adId + " doesn't exist"
                ));

        FavoriteId favoriteId = new FavoriteId(user.getId(), ad.getId());

        if (favoriteRepository.existsById(favoriteId)) {
            throw new FavoriteAlreadyExistsException(
                    "This ad is already in your favorites"
            );
        }

        Favorite favorite = new Favorite();
        favorite.setId(favoriteId);
        favorite.setUser(user);
        favorite.setAd(ad);

        favoriteRepository.save(favorite);
    }
    @Transactional(readOnly = true)
    public Page<AdResponse> getMyFavorites(Pageable pageable, Authentication authentication) {

        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with email " + authentication.getName() + " doesn't exist"
                ));

        Page<Favorite> favorites = favoriteRepository.findByUser_Id(user.getId(), pageable);

        return favorites.map(favorite -> adMapper.toResponse(favorite.getAd()));
    }
    @Transactional
    public void removeFavorite(Long adId, Authentication authentication) {

        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with email " + authentication.getName() + " doesn't exist"
                ));

        FavoriteId favoriteId = new FavoriteId(user.getId(), adId);

        if (!favoriteRepository.existsById(favoriteId)) {
            throw new ResourceNotFoundException(
                    "Favorite ad not found"
            );
        }

        favoriteRepository.deleteById(favoriteId);
    }
}
