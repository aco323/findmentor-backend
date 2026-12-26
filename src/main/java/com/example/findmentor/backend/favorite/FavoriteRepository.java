package com.example.findmentor.backend.favorite;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite,FavoriteId> {
    Page<Favorite> findByUser_Id(Long userId, Pageable pageable);
}
