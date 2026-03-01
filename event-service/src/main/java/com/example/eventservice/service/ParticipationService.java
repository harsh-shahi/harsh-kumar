package com.example.eventservice.service;

import com.example.eventservice.dto.ParticipationDTO;
import com.example.eventservice.entity.Event;
import com.example.eventservice.entity.Participation;
import com.example.eventservice.exception.ParticipationException;
import com.example.eventservice.repository.ParticipationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final EventService eventService;
    private final NotificationService notificationService;

    public ParticipationDTO registerForEvent(Long eventId, String userEmail) {
        Event event = eventService.getEventEntityById(eventId);

        // Check if user already registered
        if (participationRepository.existsByEventIdAndUserEmail(eventId, userEmail)) {
            throw new ParticipationException("User is already registered for this event");
        }

        // Get current participation count
        List<Participation> existingParticipations = participationRepository.findByEventId(eventId);
        if (existingParticipations.size() >= event.getMaxParticipants()) {
            throw new ParticipationException("Event has reached maximum participants limit");
        }

        // Create participation
        Participation participation = new Participation();
        participation.setEvent(event);
        participation.setUserEmail(userEmail);
        participation.setRegistrationDate(LocalDateTime.now());

        Participation savedParticipation = participationRepository.save(participation);

        // Create automatic notification
        String notificationMessage = "You have successfully registered for " + event.getTitle();
        notificationService.createNotification(userEmail, notificationMessage);

        return mapToDTO(savedParticipation);
    }

    @Transactional(readOnly = true)
    public List<ParticipationDTO> getParticipationsByEvent(Long eventId) {
        return participationRepository.findByEventId(eventId)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ParticipationDTO> getParticipationsByUser(String userEmail) {
        return participationRepository.findByUserEmail(userEmail)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    private ParticipationDTO mapToDTO(Participation participation) {
        ParticipationDTO dto = new ParticipationDTO();
        dto.setId(participation.getId());
        dto.setEventId(participation.getEvent().getId());
        dto.setUserEmail(participation.getUserEmail());
        dto.setRegistrationDate(participation.getRegistrationDate());
        return dto;
    }
}
