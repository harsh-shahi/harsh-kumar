package com.example.eventservice.repository;

import com.example.eventservice.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {
    Page<Notification> findByRecipientId(String recipientId, Pageable pageable);
    
    List<Notification> findByRecipientId(String recipientId);
    
    Page<Notification> findByRecipientIdAndIsRead(String recipientId, Boolean isRead, Pageable pageable);
    
    long countByRecipientIdAndIsReadFalse(String recipientId);
    
    List<Notification> findByEventId(String eventId);
}
