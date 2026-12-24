package com.example.findmentor.backend.favorite;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "user_favorites")
public class Favorite {

    @EmbeddedId
    private FavoriteId id;
    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @MapsId("adId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_id", nullable = false)
    private Ad ad;

    public Favorite() {
    }

    public FavoriteId getId() {
        return id;
    }

    public void setId(FavoriteId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public Ad getAd() {
        return ad;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setAd(Ad ad) {
        this.ad = ad;
    }
}