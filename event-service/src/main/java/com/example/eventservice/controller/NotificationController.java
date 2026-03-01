package com.example.eventservice.controller;

import com.example.eventservice.dto.NotificationDTO;
import com.example.eventservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{email}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByEmail(@PathVariable String email) {
        List<NotificationDTO> notifications = notificationService.getNotificationsByEmail(email);
        return new ResponseEntity<>(notifications, HttpStatus.OK);
    }
}
