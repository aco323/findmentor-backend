
package com.example.findmentor.backend.ad;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdImageRepository extends JpaRepository<AdImage, Long> {

    List<AdImage> findByAd_IdOrderByCreatedAtDesc(Long adId);

    Optional<AdImage> findByIdAndAd_Id(Long imageId, Long adId);

    long countByAd_Id(Long adId);
}
