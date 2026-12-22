package com.example.findmentor.backend.ad;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdRepository extends JpaRepository<Ad,Long> {
    public Page<Ad> findByCategoryId(Long id, Pageable pageable);
    public Page<Ad> findByUserId(Long id, Pageable pageable);
}
