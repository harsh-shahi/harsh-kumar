package com.example.user_service.controller;

import com.example.user_service.dto.ProfileResponse;
import com.example.user_service.dto.UpdateProfileRequest;
import com.example.user_service.dto.OrganizerSummaryResponse;
import com.example.user_service.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /**
     * GET /api/v1/me
     * Get current user's profile
     */
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile() {
        ProfileResponse response = profileService.getCurrentUserProfile();
        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/v1/me
     * Update current user's profile
     */
    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        ProfileResponse response = profileService.updateCurrentUserProfile(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/organizers/me/summary
     * Get organizer dashboard summary
     */
    @GetMapping("/organizers/me/summary")
    public ResponseEntity<OrganizerSummaryResponse> getOrganizerSummary() {
        OrganizerSummaryResponse response = profileService.getOrganizerSummary();
        return ResponseEntity.ok(response);
    }
}
