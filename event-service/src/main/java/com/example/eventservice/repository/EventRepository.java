package com.example.eventservice.repository;

import com.example.eventservice.entity.Event;
import com.example.eventservice.entity.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {
    Page<Event> findByOrganizerId(String organizerId, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE " +
           "(:city IS NULL OR e.city = :city) AND " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:searchTerm IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:fromDate IS NULL OR e.eventDate >= :fromDate) AND " +
           "(:toDate IS NULL OR e.eventDate <= :toDate)")
    Page<Event> searchEvents(
            @Param("city") String city,
            @Param("status") EventStatus status,
            @Param("searchTerm") String searchTerm,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
    
    Page<Event> findByStatusAndCurrentParticipantsLessThan(EventStatus status, Integer maxParticipants, Pageable pageable);
    
    long countByOrganizerIdAndStatus(String organizerId, EventStatus status);
}