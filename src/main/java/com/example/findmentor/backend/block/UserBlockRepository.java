package com.example.findmentor.backend.block;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBlockRepository extends JpaRepository<UserBlock, UserBlockId> {

    boolean existsByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);

    List<UserBlock> findByBlocker_IdOrderByCreatedAtDesc(Long blockerId);

    void deleteByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);
}