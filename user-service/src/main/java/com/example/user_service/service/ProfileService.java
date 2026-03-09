package com.example.user_service.service;

import com.example.user_service.dto.*;
import com.example.user_service.entity.*;
import com.example.user_service.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private final UserRepository userRepository;
    private final VolunteerProfileRepository volunteerProfileRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    /**
     * Get current user's profile
     */
    @SuppressWarnings("null")
    public ProfileResponse getCurrentUserProfile() {
        String userId = getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Object profile = null;
        if (user.getRole() == UserRole.VOLUNTEER) {
            profile = mapVolunteerProfileToDTO(user.getVolunteerProfile());
        } else if (user.getRole() == UserRole.ORGANIZER) {
            profile = mapOrganizerProfileToDTO(user.getOrganizerProfile());
        }

        return ProfileResponse.builder()
                .user(mapUserToDTO(user))
                .profile(profile)
                .build();
    }

    /**
     * Update current user's profile
     */
    @SuppressWarnings("null")
    public ProfileResponse updateCurrentUserProfile(UpdateProfileRequest request) {
        String userId = getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update basic user info
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setPhone(request.getPhone());
        }
        user.setUpdatedAt(LocalDateTime.now());

        // Update profile details
        if (user.getRole() == UserRole.VOLUNTEER) {
            updateVolunteerProfile(user, request);
        } else if (user.getRole() == UserRole.ORGANIZER) {
            updateOrganizerProfile(user, request);
        }

        userRepository.save(user);

        return getCurrentUserProfile();
    }

    /**
     * Get organizer dashboard summary
     */
    @SuppressWarnings("null")
    public OrganizerSummaryResponse getOrganizerSummary() {
        String userId = getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != UserRole.ORGANIZER) {
            throw new RuntimeException("Only organizers can access this endpoint");
        }

        OrganizerProfile organizer = user.getOrganizerProfile();

        // TODO: Query from event service (via REST or message queue)
        // For now, return placeholder data
        List<OrganizerSummaryResponse.RecentSignup> recentSignups = List.of();

        return OrganizerSummaryResponse.builder()
                .organizerId(organizer.getId())
                .activeEvents(0) // TODO: Query from event service
                .totalVolunteersSignedUp(0) // TODO: Query from event service
                .recentSignups(recentSignups)
                .build();
    }

    // Helper methods

    private void updateVolunteerProfile(User user, UpdateProfileRequest request) {
        VolunteerProfile profile = user.getVolunteerProfile();
        if (profile == null) {
            profile = new VolunteerProfile();
            profile.setUser(user);
        }

        if (request.getBio() != null && !request.getBio().isBlank()) {
            profile.setBio(request.getBio());
        }
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            profile.setSkills(new java.util.HashSet<>(request.getSkills()));
        }
        if (request.getInterests() != null && !request.getInterests().isEmpty()) {
            profile.setInterests(new java.util.HashSet<>(request.getInterests()));
        }
        profile.setUpdatedAt(LocalDateTime.now());

        volunteerProfileRepository.save(profile);
    }

    private void updateOrganizerProfile(User user, UpdateProfileRequest request) {
        OrganizerProfile profile = user.getOrganizerProfile();
        if (profile == null) {
            profile = new OrganizerProfile();
            profile.setUser(user);
        }

        if (request.getOrganization() != null && !request.getOrganization().isBlank()) {
            profile.setOrganization(request.getOrganization());
        }
        if (request.getBio() != null && !request.getBio().isBlank()) {
            profile.setBio(request.getBio());
        }
        if (request.getWebsite() != null && !request.getWebsite().isBlank()) {
            profile.setWebsite(request.getWebsite());
        }
        profile.setUpdatedAt(LocalDateTime.now());

        organizerProfileRepository.save(profile);
    }

    private VolunteerProfileDTO mapVolunteerProfileToDTO(VolunteerProfile profile) {
        if (profile == null) {
            return null;
        }
        return VolunteerProfileDTO.builder()
                .id(profile.getId())
                .bio(profile.getBio())
                .skills(profile.getSkills() != null ? profile.getSkills().stream().collect(java.util.stream.Collectors.toSet()) : java.util.Set.of())
                .interests(profile.getInterests() != null ? profile.getInterests().stream().collect(java.util.stream.Collectors.toSet()) : java.util.Set.of())
                .totalHours(0)
                .eventsParticipated(0)
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private OrganizerProfileDTO mapOrganizerProfileToDTO(OrganizerProfile profile) {
        if (profile == null) {
            return null;
        }
        return OrganizerProfileDTO.builder()
                .id(profile.getId())
                .organization(profile.getOrganization())
                .bio(profile.getBio())
                .website(profile.getWebsite())
                .totalEvents(profile.getTotalEvents())
                .totalVolunteersManaged(profile.getTotalVolunteersManaged())
                .isVerified(profile.getIsVerified())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private UserDTO mapUserToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole().toString())
                .status(user.getStatus().toString())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLogin(user.getLastLogin())
                .build();
    }

    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        return (String) auth.getPrincipal();
    }
}
