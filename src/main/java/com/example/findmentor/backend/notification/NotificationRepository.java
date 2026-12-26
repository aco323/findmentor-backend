package com.example.findmentor.backend.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipient_IdOrderByCreatedAtDesc(Long recipientId);

    List<Notification> findByRecipient_IdAndIsReadFalseOrderByCreatedAtDesc(
            Long recipientId
    );

    long countByRecipient_IdAndIsReadFalse(Long recipientId);
}