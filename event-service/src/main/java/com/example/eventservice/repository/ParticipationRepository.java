package com.example.eventservice.repository;

import com.example.eventservice.entity.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByEventIdAndUserEmail(Long eventId, String userEmail);

    List<Participation> findByEventId(Long eventId);

    List<Participation> findByUserEmail(String userEmail);
}