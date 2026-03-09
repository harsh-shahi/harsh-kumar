package com.example.eventservice.service;

import com.example.eventservice.dto.EventDTO;
import com.example.eventservice.dto.CreateEventRequest;
import com.example.eventservice.dto.UpdateEventRequest;
import com.example.eventservice.entity.Event;
import com.example.eventservice.entity.EventStatus;
import com.example.eventservice.exception.EventNotFoundException;
import com.example.eventservice.exception.EventException;
import com.example.eventservice.repository.EventRepository;
import com.example.eventservice.repository.ParticipationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final ParticipationRepository participationRepository;
    private final NotificationService notificationService;

    /**
     * Create a new event with full details
     */
    @SuppressWarnings("null")
    public EventDTO createEvent(String organizerId, CreateEventRequest request) {
        if (request.getEventDate() == null || request.getEventDate().isBefore(LocalDateTime.now())) {
            throw new EventException("Event date must be in the future");
        }

        if (request.getMaxParticipants() == null || request.getMaxParticipants() <= 0) {
            throw new EventException("Max participants must be greater than 0");
        }

        Event event = Event.builder()
            .id(UUID.randomUUID().toString())
            .organizerId(organizerId)
            .title(request.getTitle())
            .description(request.getDescription())
            .location(request.getLocation())
            .city(request.getCity())
            .latitude(request.getLatitude())
            .longitude(request.getLongitude())
            .eventDate(request.getEventDate())
            .eventEndDate(request.getEventEndDate() != null ? request.getEventEndDate() : request.getEventDate().plusHours(2))
            .maxParticipants(request.getMaxParticipants())
            .currentParticipants(0)
            .status(EventStatus.OPEN)
            .imageUrl(request.getImageUrl())
            .isFeatured(false)
            .build();

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            event.setTags(request.getTags());
        }

        Event savedEvent = eventRepository.save(event);
        return mapToDTO(savedEvent);
    }

    /**
     * Get paginated list of events with advanced filtering
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<EventDTO> listEvents(String city, EventStatus status, String searchTerm, 
                                      LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable) {
        Page<Event> events = eventRepository.searchEvents(city, status, searchTerm, fromDate, toDate, pageable);
        return events.map(this::mapToDTO);
    }

    /**
     * Get single event with full details
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public EventDTO getEventDetails(String eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));
        return mapToDTO(event);
    }

    /**
     * Update event details (title, description, required volunteers)
     */
    @SuppressWarnings("null")
    public EventDTO updateEvent(String eventId, UpdateEventRequest request) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));

        if (event.isCancelled()) {
            throw new EventException("Cannot update a cancelled event");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            event.setTitle(request.getTitle());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            event.setDescription(request.getDescription());
        }
        if (request.getRequiredVolunteers() != null && request.getRequiredVolunteers() > 0) {
            event.setMaxParticipants(request.getRequiredVolunteers());
        }

        Event updatedEvent = eventRepository.save(event);
        return mapToDTO(updatedEvent);
    }

    /**
     * Cancel an event and notify all registered volunteers
     */
    @SuppressWarnings("null")
    public EventDTO cancelEvent(String eventId, String cancellationReason) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));

        if (event.isCancelled()) {
            throw new EventException("Event is already cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        event.setCancellationReason(cancellationReason);

        Event cancelledEvent = eventRepository.save(event);

        // Notify all registered volunteers about cancellation
        notificationService.notifyEventCancellation(eventId, event.getTitle(), cancellationReason);

        return mapToDTO(cancelledEvent);
    }

    /**
     * Get event by ID - Internal use by other services
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Event getEventEntityById(String eventId) {
        return eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));
    }

    /**
     * Get events organized by a specific organizer
     */
    @Transactional(readOnly = true)
    public Page<EventDTO> getOrganizerEvents(String organizerId, Pageable pageable) {
        Page<Event> events = eventRepository.findByOrganizerId(organizerId, pageable);
        return events.map(this::mapToDTO);
    }

    /**
     * Get available events (open with available spots)
     */
    @Transactional(readOnly = true)
    public Page<EventDTO> getAvailableEvents(Pageable pageable) {
        Page<Event> events = eventRepository.findByStatusAndCurrentParticipantsLessThan(
            EventStatus.OPEN, Integer.MAX_VALUE, pageable
        );
        return events.map(this::mapToDTO);
    }

    /**
     * Count active events for an organizer
     */
    @Transactional(readOnly = true)
    public long countActiveEventsForOrganizer(String organizerId) {
        return eventRepository.countByOrganizerIdAndStatus(organizerId, EventStatus.OPEN);
    }

    /**
     * Get all volunteers/participants for an event
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<com.example.eventservice.dto.ParticipationDTO> getEventVolunteers(String eventId, Pageable pageable) {
        // Verify event exists
        eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));

        return participationRepository.findByEventId(eventId, pageable)
            .map(this::mapParticipationToDTO);
    }

    /**
     * Helper to map Participation to DTO
     */
    private com.example.eventservice.dto.ParticipationDTO mapParticipationToDTO(
            com.example.eventservice.entity.Participation participation) {
        com.example.eventservice.dto.ParticipationDTO dto = new com.example.eventservice.dto.ParticipationDTO();
        dto.setId(participation.getId());
        dto.setEventId(participation.getEvent().getId());
        dto.setVolunteerId(participation.getVolunteerId());
        dto.setStatus(participation.getStatus());
        dto.setWaitlistStatus(participation.getWaitlistStatus());
        dto.setHoursContributed(participation.getHoursContributed());
        dto.setRolePlayed(participation.getRolePlayed());
        dto.setIsAttended(participation.getIsAttended());
        dto.setRegisteredAt(participation.getRegisteredAt());
        dto.setUpdatedAt(participation.getUpdatedAt());
        dto.setAttendedAt(participation.getAttendedAt());
        return dto;
    }

    /**
     * Map Event entity to EventDTO
     */
    private EventDTO mapToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setOrganizerId(event.getOrganizerId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setLocation(event.getLocation());
        dto.setCity(event.getCity());
        dto.setLatitude(event.getLatitude());
        dto.setLongitude(event.getLongitude());
        dto.setEventDate(event.getEventDate());
        dto.setEventEndDate(event.getEventEndDate());
        dto.setMaxParticipants(event.getMaxParticipants());
        dto.setCurrentParticipants(event.getCurrentParticipants());
        dto.setStatus(event.getStatus().toString());
        dto.setImageUrl(event.getImageUrl());
        dto.setIsFeatured(event.getIsFeatured());
        dto.setTags(event.getTags());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }
}