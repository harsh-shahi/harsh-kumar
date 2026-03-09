package com.example.eventservice.controller;

import com.example.eventservice.dto.*;
import com.example.eventservice.entity.EventStatus;
import com.example.eventservice.service.EventService;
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
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    /**
     * POST /api/v1/events
     * Organizer creates a new event
     */
    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody CreateEventRequest request) {
        String organizerId = getCurrentUserId();
        EventDTO eventDTO = eventService.createEvent(organizerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventDTO);
    }

    /**
     * GET /api/v1/events
     * List all events with pagination and filters
     * Query params: from, to, city, tags, q, availableOnly, page, limit
     */
    @GetMapping
    public ResponseEntity<Page<EventDTO>> listEvents(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "false") Boolean availableOnly,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        LocalDateTime fromDate = from != null ? LocalDateTime.parse(from, DATE_FORMATTER) : null;
        LocalDateTime toDate = to != null ? LocalDateTime.parse(to, DATE_FORMATTER) : null;
        EventStatus status = availableOnly ? EventStatus.OPEN : null;
        
        Pageable pageable = PageRequest.of(page, limit);
        Page<EventDTO> events = eventService.listEvents(city, status, q, fromDate, toDate, pageable);
        
        return ResponseEntity.ok(events);
    }

    /**
     * GET /api/v1/events/{eventId}
     * Get event details
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<EventDTO> getEventDetails(@PathVariable String eventId) {
        EventDTO eventDTO = eventService.getEventDetails(eventId);
        return ResponseEntity.ok(eventDTO);
    }

    /**
     * PATCH /api/v1/events/{eventId}
     * Organizer updates an event
     */
    @PatchMapping("/{eventId}")
    public ResponseEntity<EventDTO> updateEvent(
            @PathVariable String eventId,
            @Valid @RequestBody UpdateEventRequest request) {
        EventDTO eventDTO = eventService.updateEvent(eventId, request);
        return ResponseEntity.ok(eventDTO);
    }

    /**
     * POST /api/v1/events/{eventId}/cancel
     * Organizer cancels an event
     */
    @PostMapping("/{eventId}/cancel")
    public ResponseEntity<EventDTO> cancelEvent(
            @PathVariable String eventId,
            @Valid @RequestBody CancelEventRequest request) {
        EventDTO eventDTO = eventService.cancelEvent(eventId, request.getCancellationReason());
        return ResponseEntity.ok(eventDTO);
    }

    /**
     * GET /api/v1/events/{eventId}/volunteers
     * Organizer views volunteers signed up for event
     */
    @GetMapping("/{eventId}/volunteers")
    public ResponseEntity<Page<com.example.eventservice.dto.ParticipationDTO>> getEventVolunteers(
            @PathVariable String eventId,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        Pageable pageable = PageRequest.of(page, limit);
        Page<com.example.eventservice.dto.ParticipationDTO> volunteers = eventService.getEventVolunteers(eventId, pageable);
        return ResponseEntity.ok(volunteers);
    }

    /**
     * Extract current user ID from JWT token (principal)
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }
}
