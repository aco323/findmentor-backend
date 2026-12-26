package com.example.findmentor.backend.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByReviewee_Id(Long revieweeId);

    Optional<Review> findByReviewer_IdAndReviewee_Id(Long reviewerId,
            Long revieweeId);

    boolean existsByReviewer_IdAndReviewee_Id(Long reviewerId, Long revieweeId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewee.id = :revieweeId")
    Double findAverageRatingByRevieweeId(@Param("revieweeId") Long revieweeId);

    long countByReviewee_Id(Long revieweeId);
}