package com.example.eventservice.service;

import com.example.eventservice.dto.NotificationDTO;
import com.example.eventservice.entity.Notification;
import com.example.eventservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationDTO createNotification(String userEmail, String message) {
        Notification notification = new Notification();
        notification.setUserEmail(userEmail);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);
        return mapToDTO(savedNotification);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsByEmail(String userEmail) {
        return notificationRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    private NotificationDTO mapToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setUserEmail(notification.getUserEmail());
        dto.setMessage(notification.getMessage());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}
