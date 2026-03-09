package com.example.user_service.repository;

import com.example.user_service.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, String> {
    Optional<OrganizerProfile> findByUserId(String userId);
}
