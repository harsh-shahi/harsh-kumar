package com.example.user_service.service;

import com.example.user_service.dto.*;
import com.example.user_service.entity.*;
import com.example.user_service.repository.*;
import com.example.user_service.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final VolunteerProfileRepository volunteerProfileRepository;
    private final OrganizerProfileRepository organizerProfileRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register new user (VOLUNTEER or ORGANIZER)
     */
    @SuppressWarnings("null")
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Create user
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.valueOf(request.getRole()))
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        // Create profile based on role
        if ("VOLUNTEER".equals(request.getRole())) {
            createVolunteerProfile(savedUser, request.getProfile());
        } else if ("ORGANIZER".equals(request.getRole())) {
            createOrganizerProfile(savedUser, request.getProfile());
        }

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole().toString());
        String refreshToken = tokenProvider.generateRefreshToken(savedUser.getId());

        // Save refresh token
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(savedUser)
                .token(refreshToken)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .user(mapUserToDTO(savedUser))
                .tokens(TokenResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .expiresIn(900L)
                        .build())
                .build();
    }

    /**
     * Login user
     */
    @SuppressWarnings("null")
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().toString());
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        // Save refresh token
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(user)
                .token(refreshToken)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return AuthResponse.builder()
                .user(mapUserToDTO(user))
                .tokens(TokenResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .expiresIn(900L)
                        .build())
                .build();
    }

    /**
     * Refresh access token
     */
    public RefreshTokenResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }

        User user = token.getUser();

        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().toString());

        return RefreshTokenResponse.builder()
                .accessToken(accessToken)
                .build();
    }

    /**
     * Logout user
     */
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(refreshTokenRepository::delete);
    }

    // Helper methods

    private void createVolunteerProfile(User user, RegisterRequest.VolunteerProfileRequest profileData) {
        VolunteerProfile profile = VolunteerProfile.builder()
                .user(user)
                .bio(profileData != null ? profileData.getBio() : "")
                .skills(profileData != null && profileData.getSkills() != null ? 
                    new java.util.HashSet<>(profileData.getSkills()) : new java.util.HashSet<>())
                .interests(profileData != null && profileData.getInterests() != null ? 
                    new java.util.HashSet<>(profileData.getInterests()) : new java.util.HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        @SuppressWarnings({"null", "unused"})
        var savedVolunteerProfile = volunteerProfileRepository.save(profile);
    }

    private void createOrganizerProfile(User user, RegisterRequest.VolunteerProfileRequest profileData) {
        OrganizerProfile profile = OrganizerProfile.builder()
                .user(user)
                .bio(profileData != null ? profileData.getBio() : "")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        @SuppressWarnings({"null", "unused"})
        var savedOrganizerProfile = organizerProfileRepository.save(profile);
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
                .build();
    }
}
