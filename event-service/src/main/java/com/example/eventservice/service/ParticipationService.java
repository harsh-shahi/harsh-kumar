package com.example.eventservice.service;

import com.example.eventservice.dto.ParticipationDTO;
import com.example.eventservice.dto.SignupEventRequest;
import com.example.eventservice.dto.UpdateParticipationRequest;
import com.example.eventservice.entity.Event;
import com.example.eventservice.entity.Participation;
import com.example.eventservice.entity.ParticipationStatus;
import com.example.eventservice.exception.ParticipationException;
import com.example.eventservice.exception.EventNotFoundException;
import com.example.eventservice.repository.ParticipationRepository;
import com.example.eventservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    /**
     * Sign up a volunteer for an event
     */
    @SuppressWarnings("null")
    public ParticipationDTO signupForEvent(String eventId, String volunteerId, SignupEventRequest request) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));

        // Check if event is cancelled
        if (event.isCancelled()) {
            throw new ParticipationException("Cannot signup for a cancelled event");
        }

        // Check if user already registered
        if (participationRepository.findByEventIdAndVolunteerId(eventId, volunteerId).isPresent()) {
            throw new ParticipationException("Volunteer is already registered for this event");
        }

        // Check if event has capacity
        if (event.isFull()) {
            throw new ParticipationException("Event has reached maximum participants limit");
        }

        // Create participation
        Participation participation = Participation.builder()
            .id(UUID.randomUUID().toString())
            .event(event)
            .volunteerId(volunteerId)
            .status(ParticipationStatus.REGISTERED)
            .hoursContributed(0)
            .isAttended(false)
            .build();

        Participation savedParticipation = participationRepository.save(participation);

        // Increment event participant count
        event.setCurrentParticipants(event.getCurrentParticipants() + 1);
        eventRepository.save(event);

        // Notify organizer about new signup
        notificationService.notifyOrganizerSignup(event.getOrganizerId(), eventId, volunteerId, event.getTitle());

        return mapToDTO(savedParticipation);
    }

    /**
     * Cancel participation for a volunteer
     */
    @SuppressWarnings("null")
    public ParticipationDTO cancelParticipation(String participationId, String volunteerId, String cancellationReason) {
        Participation participation = participationRepository.findById(participationId)
            .orElseThrow(() -> new ParticipationException("Participation not found with id: " + participationId));

        // Verify ownership
        if (!participation.getVolunteerId().equals(volunteerId)) {
            throw new ParticipationException("You can only cancel your own participation");
        }

        if (participation.getStatus() == ParticipationStatus.CANCELLED) {
            throw new ParticipationException("Participation is already cancelled");
        }

        participation.setStatus(ParticipationStatus.CANCELLED);
        participation.setCancellationReason(cancellationReason);

        Participation cancelledParticipation = participationRepository.save(participation);

        // Decrement event participant count
        Event event = participation.getEvent();
        event.setCurrentParticipants(Math.max(0, event.getCurrentParticipants() - 1));
        eventRepository.save(event);

        // Notify organizer about cancellation
        notificationService.notifyOrganizerCancellation(event.getOrganizerId(), event.getId(), volunteerId, event.getTitle());

        return mapToDTO(cancelledParticipation);
    }

    /**
     * Get participation history for a volunteer with pagination
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<ParticipationDTO> getParticipationHistory(String volunteerId, ParticipationStatus status, Pageable pageable) {
        Page<Participation> participations;
        
        if (status != null) {
            participations = participationRepository.findByVolunteerIdAndStatus(volunteerId, status, pageable);
        } else {
            participations = participationRepository.findByVolunteerId(volunteerId, pageable);
        }

        return participations.map(this::mapToDTO);
    }

    /**
     * Get participation by date range
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<ParticipationDTO> getParticipationHistory(String volunteerId, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Page<Participation> participations = participationRepository.findByVolunteerIdAndRegisteredAtBetween(volunteerId, from, to, pageable);
        return participations.map(this::mapToDTO);
    }

    /**
     * Get all participations for a volunteer (admin view)
     */
    @Transactional(readOnly = true)
    public List<ParticipationDTO> getAllVolunteerParticipations(String volunteerId) {
        List<Participation> participations = participationRepository.findByVolunteerId(volunteerId);
        return participations.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Update participation - mark attendance, update role played
     */
    @SuppressWarnings("null")
    public ParticipationDTO updateParticipation(String participationId, UpdateParticipationRequest request) {
        Participation participation = participationRepository.findById(participationId)
            .orElseThrow(() -> new ParticipationException("Participation not found with id: " + participationId));

        if (request.getRolePlayed() != null) {
            participation.setRolePlayed(request.getRolePlayed());
        }
        if (request.getStatus() != null) {
            participation.setStatus(ParticipationStatus.valueOf(request.getStatus().toUpperCase()));
        }

        Participation updatedParticipation = participationRepository.save(participation);
        return mapToDTO(updatedParticipation);
    }

    /**
     * Get all participations for a specific event
     */
    @Transactional(readOnly = true)
    public Page<ParticipationDTO> getEventParticipations(String eventId, Pageable pageable) {
        Page<Participation> participations = participationRepository.findByEventId(eventId, pageable);
        return participations.map(this::mapToDTO);
    }

    /**
     * Get single participation details
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public ParticipationDTO getParticipationDetails(String participationId) {
        Participation participation = participationRepository.findById(participationId)
            .orElseThrow(() -> new ParticipationException("Participation not found with id: " + participationId));
        return mapToDTO(participation);
    }

    /**
     * Check if volunteer is already registered for event
     */
    @Transactional(readOnly = true)
    public boolean isVolunteerRegisteredForEvent(String eventId, String volunteerId) {
        return participationRepository.findByEventIdAndVolunteerId(eventId, volunteerId).isPresent();
    }

    /**
     * Count total registered participants for an event
     */
    @Transactional(readOnly = true)
    public long countEventParticipants(String eventId) {
        return participationRepository.countByEventIdAndStatus(eventId, ParticipationStatus.REGISTERED);
    }

    /**
     * Map Participation entity to ParticipationDTO
     */
    private ParticipationDTO mapToDTO(Participation participation) {
        ParticipationDTO dto = new ParticipationDTO();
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
}
