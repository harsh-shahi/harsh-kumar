package com.example.eventservice.service;

import com.example.eventservice.dto.NotificationDTO;
import com.example.eventservice.entity.Notification;
import com.example.eventservice.entity.NotificationType;
import com.example.eventservice.entity.Event;
import com.example.eventservice.repository.NotificationRepository;
import com.example.eventservice.repository.EventRepository;
import com.example.eventservice.exception.NotificationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EventRepository eventRepository;

    /**
     * Get notifications for a user with pagination
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getNotifications(String recipientId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByRecipientId(recipientId, pageable);
        return notifications.map(this::mapToDTO);
    }

    /**
     * Get unread notifications for a user
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getUnreadNotifications(String recipientId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByRecipientIdAndIsRead(recipientId, false, pageable);
        return notifications.map(this::mapToDTO);
    }

    /**
     * Get count of unread notifications for a user
     */
    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(String recipientId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(recipientId);
    }

    /**
     * Mark a single notification as read
     */
    @SuppressWarnings("null")
    public NotificationDTO markNotificationRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new NotificationException("Notification not found with id: " + notificationId));

        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        Notification updatedNotification = notificationRepository.save(notification);
        return mapToDTO(updatedNotification);
    }

    /**
     * Mark all notifications as read for a user
     */
    public void markAllNotificationsRead(String recipientId) {
        List<Notification> unreadNotifications = notificationRepository.findByRecipientIdAndIsRead(
            recipientId, false, org.springframework.data.domain.Pageable.unpaged()
        ).getContent();

        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        notificationRepository.saveAll(unreadNotifications);
    }

    /**
     * Delete a notification
     */
    @SuppressWarnings("null")
    public void deleteNotification(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new NotificationException("Notification not found with id: " + notificationId));
        notificationRepository.delete(notification);
    }

    /**
     * Notify organizer when volunteer signs up for event
     */
    @SuppressWarnings("null")
    public void notifyOrganizerSignup(String organizerId, String eventId, String volunteerId, String eventTitle) {
        Event event = eventRepository.findById(eventId).orElse(null);

        Notification notification = Notification.builder()
            .id(UUID.randomUUID().toString())
            .recipientId(organizerId)
            .senderId(volunteerId)  // Volunteer who signed up
            .event(event)
            .title("New Volunteer Signup")
            .message("A volunteer has signed up for your event: " + eventTitle)
            .type(NotificationType.SIGNUP_CONFIRMATION)
            .isRead(false)
            .actionUrl("/events/" + eventId)
            .build();

        notificationRepository.save(notification);
    }

    /**
     * Notify organizer when volunteer cancels participation
     */
    @SuppressWarnings("null")
    public void notifyOrganizerCancellation(String organizerId, String eventId, String volunteerId, String eventTitle) {
        Event event = eventRepository.findById(eventId).orElse(null);

        Notification notification = Notification.builder()
            .id(UUID.randomUUID().toString())
            .recipientId(organizerId)
            .senderId(volunteerId)  // Volunteer who cancelled
            .event(event)
            .title("Volunteer Cancelled Participation")
            .message("A volunteer has cancelled their participation for: " + eventTitle)
            .type(NotificationType.SIGNUP_REJECTED)
            .isRead(false)
            .actionUrl("/events/" + eventId)
            .build();

        notificationRepository.save(notification);
    }

    /**
     * Notify all volunteers when event is cancelled
     */
    @SuppressWarnings("null")
    public void notifyEventCancellation(String eventId, String eventTitle, String cancellationReason) {
        Event event = eventRepository.findById(eventId).orElse(null);
        
        if (event == null) {
            return;
        }

        // Get all registered volunteers for this event
        List<Notification> notifications = event.getParticipations().stream()
            .map(participation -> Notification.builder()
                .id(UUID.randomUUID().toString())
                .recipientId(participation.getVolunteerId())
                .senderId(event.getOrganizerId())
                .event(event)
                .title("Event Cancelled: " + eventTitle)
                .message("The event " + eventTitle + " has been cancelled. Reason: " + cancellationReason)
                .type(NotificationType.EVENT_CANCELLED)
                .isRead(false)
                .actionUrl("/events/" + eventId)
                .build())
            .collect(Collectors.toList());

        notificationRepository.saveAll(notifications);
    }

    /**
     * Create generic notification
     */
    @SuppressWarnings("null")
    public NotificationDTO createNotification(String recipientId, String title, String message) {
        Notification notification = Notification.builder()
            .id(UUID.randomUUID().toString())
            .recipientId(recipientId)
            .title(title)
            .message(message)
            .type(NotificationType.GENERAL)
            .isRead(false)
            .build();

        Notification savedNotification = notificationRepository.save(notification);
        return mapToDTO(savedNotification);
    }

    /**
     * Create notification with specific type
     */
    @SuppressWarnings("null")
    public NotificationDTO createNotificationWithType(String recipientId, String title, String message, 
                                                      NotificationType type, String actionUrl) {
        Notification notification = Notification.builder()
            .id(UUID.randomUUID().toString())
            .recipientId(recipientId)
            .title(title)
            .message(message)
            .type(type)
            .isRead(false)
            .actionUrl(actionUrl)
            .build();

        Notification savedNotification = notificationRepository.save(notification);
        return mapToDTO(savedNotification);
    }

    /**
     * Get all notifications for an event (admin view)
     */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getEventNotifications(String eventId) {
        List<Notification> notifications = notificationRepository.findByEventId(eventId);
        return notifications.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get single notification details
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public NotificationDTO getNotificationDetails(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new NotificationException("Notification not found with id: " + notificationId));
        return mapToDTO(notification);
    }

    /**
     * Map Notification entity to NotificationDTO
     */
    private NotificationDTO mapToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setRecipientId(notification.getRecipientId());
        dto.setSenderId(notification.getSenderId());
        dto.setEventId(notification.getEvent() != null ? notification.getEvent().getId() : null);
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setIsRead(notification.getIsRead());
        dto.setActionUrl(notification.getActionUrl());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setReadAt(notification.getReadAt());
        return dto;
    }
}
