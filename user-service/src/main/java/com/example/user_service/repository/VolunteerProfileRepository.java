package com.example.user_service.repository;

import com.example.user_service.entity.VolunteerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, String> {
    Optional<VolunteerProfile> findByUserId(String userId);
}
