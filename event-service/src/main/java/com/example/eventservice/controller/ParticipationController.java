package com.example.eventservice.controller;

import com.example.eventservice.dto.*;
import com.example.eventservice.entity.ParticipationStatus;
import com.example.eventservice.service.ParticipationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParticipationController {

    private final ParticipationService participationService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    /**
     * POST /api/v1/events/{eventId}/signup
     * Volunteer signs up for an event
     */
    @PostMapping("/events/{eventId}/signup")
    public ResponseEntity<ParticipationDTO> signupEvent(
            @PathVariable String eventId,
            @Valid @RequestBody SignupEventRequest request) {
        String volunteerId = getCurrentUserId();
        ParticipationDTO dto = participationService.signupForEvent(eventId, volunteerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    /**
     * POST /api/v1/participations/{participationId}/cancel
     * Volunteer cancels participation
     */
    @PostMapping("/participations/{participationId}/cancel")
    public ResponseEntity<ParticipationDTO> cancelParticipation(
            @PathVariable String participationId,
            @Valid @RequestBody CancelParticipationRequest request) {
        String volunteerId = getCurrentUserId();
        ParticipationDTO dto = participationService.cancelParticipation(
            participationId, 
            volunteerId, 
            request.getReason()
        );
        return ResponseEntity.ok(dto);
    }

    /**
     * GET /api/v1/volunteers/me/participations
     * Get current volunteer's participation history
     * Query params: status, from, to, page, limit
     */
    @GetMapping("/volunteers/me/participations")
    public ResponseEntity<Page<ParticipationDTO>> getMyParticipations(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        String volunteerId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, limit);
        
        Page<ParticipationDTO> participations;
        
        if (from != null && to != null) {
            LocalDateTime fromDate = LocalDateTime.parse(from, DATE_FORMATTER);
            LocalDateTime toDate = LocalDateTime.parse(to, DATE_FORMATTER);
            participations = participationService.getParticipationHistory(volunteerId, fromDate, toDate, pageable);
        } else if (status != null) {
            ParticipationStatus participationStatus = ParticipationStatus.valueOf(status.toUpperCase());
            participations = participationService.getParticipationHistory(volunteerId, participationStatus, pageable);
        } else {
            participations = participationService.getParticipationHistory(volunteerId, null, pageable);
        }
        
        return ResponseEntity.ok(participations);
    }

    /**
     * PATCH /api/v1/participations/{participationId}
     * Organizer marks attendance or updates role played
     */
    @PatchMapping("/participations/{participationId}")
    public ResponseEntity<ParticipationDTO> updateParticipation(
            @PathVariable String participationId,
            @Valid @RequestBody UpdateParticipationRequest request) {
        ParticipationDTO dto = participationService.updateParticipation(participationId, request);
        return ResponseEntity.ok(dto);
    }

    /**
     * Extract current user ID from JWT token (principal)
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }
}
