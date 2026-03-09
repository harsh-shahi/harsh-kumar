package com.example.eventservice.controller;

import com.example.eventservice.dto.MarkNotificationReadRequest;
import com.example.eventservice.dto.NotificationDTO;
import com.example.eventservice.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * GET /api/v1/notifications
     * List notifications for current user
     * Query params: read, page, limit
     */
    @GetMapping
    public ResponseEntity<Page<NotificationDTO>> getNotifications(
            @RequestParam(required = false) Boolean read,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        String recipientId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, limit);
        
        Page<NotificationDTO> notifications;
        if (read != null && read) {
            notifications = notificationService.getUnreadNotifications(recipientId, pageable);
        } else {
            notifications = notificationService.getNotifications(recipientId, pageable);
        }
        
        return ResponseEntity.ok(notifications);
    }

    /**
     * PATCH /api/v1/notifications/{notificationId}
     * Mark notification as read
     */
    @PatchMapping("/{notificationId}")
    public ResponseEntity<NotificationDTO> markNotificationRead(
            @PathVariable String notificationId,
            @Valid @RequestBody MarkNotificationReadRequest request) {
        
        NotificationDTO notification = notificationService.markNotificationRead(notificationId);
        return ResponseEntity.ok(notification);
    }

    /**
     * POST /api/v1/notifications/mark-all-read
     * Mark all notifications as read for current user
     */
    @PostMapping("/mark-all-read")
    public ResponseEntity<Void> markAllNotificationsRead() {
        String recipientId = getCurrentUserId();
        notificationService.markAllNotificationsRead(recipientId);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/v1/notifications/unread-count
     * Get count of unread notifications for current user
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {
        String recipientId = getCurrentUserId();
        long unreadCount = notificationService.getUnreadNotificationCount(recipientId);
        return ResponseEntity.ok(unreadCount);
    }

    /**
     * Extract current user ID from JWT token (principal)
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }
}
