package com.example.eventservice.repository;

import com.example.eventservice.entity.Participation;
import com.example.eventservice.entity.ParticipationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, String> {
    Optional<Participation> findByEventIdAndVolunteerId(String eventId, String volunteerId);
    
    Page<Participation> findByVolunteerIdAndStatus(String volunteerId, ParticipationStatus status, Pageable pageable);
    
    Page<Participation> findByVolunteerIdAndRegisteredAtBetween(String volunteerId, LocalDateTime from, LocalDateTime to, Pageable pageable);
    
    Page<Participation> findByVolunteerId(String volunteerId, Pageable pageable);
    
    List<Participation> findByVolunteerId(String volunteerId);
    
    Page<Participation> findByEventId(String eventId, Pageable pageable);
    
    List<Participation> findByEventId(String eventId);
    
    List<Participation> findByEventIdAndStatus(String eventId, ParticipationStatus status);
    
    long countByEventIdAndStatus(String eventId, ParticipationStatus status);
    
    long countByEventIdAndVolunteerIdAndStatus(String eventId, String volunteerId, ParticipationStatus status);
}