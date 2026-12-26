package com.example.findmentor.backend.message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySender_IdAndReceiver_IdOrSender_IdAndReceiver_IdOrderByCreatedAtAsc(
            Long senderId,
            Long receiverId,
            Long receiverId2,
            Long senderId2
    );

    List<Message> findByReceiver_IdAndReadAtIsNull(Long receiverId);

    long countByReceiver_IdAndReadAtIsNull(Long receiverId);
    List<Message> findBySender_IdAndReceiver_IdAndReadAtIsNull(
            Long senderId,
            Long receiverId
    );
}