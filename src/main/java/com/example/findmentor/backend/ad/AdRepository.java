package com.example.findmentor.backend.ad;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdRepository extends JpaRepository<Ad,Long> {
    public Page<Ad> findByCategoryId(Long id, Pageable pageable);
    public Page<Ad> findByUserId(Long id, Pageable pageable);
    @Query("SELECT a FROM Ad a WHERE LOWER(a.title) LIKE CONCAT('%', :keyword, '%') OR LOWER(a.description) LIKE CONCAT('%', :keyword, '%')")
    public Page<Ad> searchAd(Pageable pageable, @Param("keyword") String keyword);
}
