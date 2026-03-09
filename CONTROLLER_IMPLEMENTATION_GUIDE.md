# Controller Implementation Examples

## User Service - AuthController

```java
package com.example.user_service.controller;

import com.example.user_service.dto.*;
import com.example.user_service.service.AuthService;
import com.example.user_service.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse tokens = refreshTokenService.refreshToken(request.getRefreshToken());
        return new ResponseEntity<>(tokens, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenService.revokeToken(request.getRefreshToken());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
```

## User Service - ProfileController

```java
package com.example.user_service.controller;

import com.example.user_service.dto.*;
import com.example.user_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication authentication) {
        String userId = authentication.getName();
        ProfileResponse profile = profileService.getProfile(userId);
        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        String userId = authentication.getName();
        ProfileResponse profile = profileService.updateProfile(userId, request);
        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @GetMapping("/organizers/me/summary")
    public ResponseEntity<OrganizerSummaryDTO> getOrganizerSummary(Authentication authentication) {
        String organizerId = authentication.getName();
        OrganizerSummaryDTO summary = profileService.getOrganizerSummary(organizerId);
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
}
```

## Event Service - EventController

```java
package com.example.eventservice.controller;

import com.example.eventservice.dto.*;
import com.example.eventservice.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Validated
public class EventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(
            Authentication authentication,
            @Valid @RequestBody CreateEventRequest request) {
        String organizerId = authentication.getName();
        EventDTO event = eventService.createEvent(organizerId, request);
        return new ResponseEntity<>(event, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<EventDTO>> getEvents(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "false") Boolean availableOnly) {
        
        PaginatedResponse<EventDTO> response = eventService.searchEvents(
            page, limit, city, search, from, to, availableOnly
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable String eventId) {
        EventDTO event = eventService.getEventById(eventId);
        return new ResponseEntity<>(event, HttpStatus.OK);
    }

    @PatchMapping("/{eventId}")
    public ResponseEntity<EventDTO> updateEvent(
            Authentication authentication,
            @PathVariable String eventId,
            @Valid @RequestBody CreateEventRequest request) {
        String organizerId = authentication.getName();
        EventDTO event = eventService.updateEvent(organizerId, eventId, request);
        return new ResponseEntity<>(event, HttpStatus.OK);
    }

    @PostMapping("/{eventId}/cancel")
    public ResponseEntity<EventDTO> cancelEvent(
            Authentication authentication,
            @PathVariable String eventId,
            @Valid @RequestBody CancelEventRequest request) {
        String organizerId = authentication.getName();
        EventDTO event = eventService.cancelEvent(organizerId, eventId, request);
        return new ResponseEntity<>(event, HttpStatus.OK);
    }
}
```

## Event Service - ParticipationController

```java
package com.example.eventservice.controller;

import com.example.eventservice.dto.*;
import com.example.eventservice.service.ParticipationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class ParticipationController {

    private final ParticipationService participationService;

    @PostMapping("/events/{eventId}/signup")
    public ResponseEntity<ParticipationDTO> signupForEvent(
            Authentication authentication,
            @PathVariable String eventId,
            @RequestBody(required = false) SignupRequest request) {
        String volunteerId = authentication.getName();
        boolean allowWaitlist = request != null && request.getAllowWaitlist() != null 
            ? request.getAllowWaitlist() : true;
        
        ParticipationDTO participation = participationService.signupForEvent(
            volunteerId, eventId, allowWaitlist
        );
        return new ResponseEntity<>(participation, HttpStatus.CREATED);
    }

    @PostMapping("/participations/{participationId}/cancel")
    public ResponseEntity<ParticipationDTO> cancelSignup(
            Authentication authentication,
            @PathVariable String participationId,
            @Valid @RequestBody SignupRequest.CancelSignupRequest request) {
        String volunteerId = authentication.getName();
        ParticipationDTO participation = participationService.cancelSignup(
            volunteerId, participationId, request.getCancelReason()
        );
        return new ResponseEntity<>(participation, HttpStatus.OK);
    }

    @GetMapping("/volunteers/me/participations")
    public ResponseEntity<PaginatedResponse<ParticipationDTO>> getMyParticipations(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        
        String volunteerId = authentication.getName();
        PaginatedResponse<ParticipationDTO> response = participationService.getParticipations(
            volunteerId, page, limit, status, from, to
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/participations/{participationId}")
    public ResponseEntity<ParticipationDTO> markAttendance(
            Authentication authentication,
            @PathVariable String participationId,
            @Valid @RequestBody MarkAttendanceRequest request) {
        String organizerId = authentication.getName();
        ParticipationDTO participation = participationService.markAttendance(
            organizerId, participationId, request
        );
        return new ResponseEntity<>(participation, HttpStatus.OK);
    }
}
```

## Event Service - NotificationController

```java
package com.example.eventservice.controller;

import com.example.eventservice.dto.*;
import com.example.eventservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<PaginatedResponse<NotificationDTO>> getNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Boolean unreadOnly) {
        
        String recipientId = authentication.getName();
        PaginatedResponse<NotificationDTO> response = notificationService.getNotifications(
            recipientId, page, limit, unreadOnly != null && unreadOnly
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/{notificationId}")
    public ResponseEntity<NotificationDTO> markAsRead(
            Authentication authentication,
            @PathVariable String notificationId) {
        String recipientId = authentication.getName();
        NotificationDTO notification = notificationService.markAsRead(recipientId, notificationId);
        return new ResponseEntity<>(notification, HttpStatus.OK);
    }
}
```

## API Gateway Configuration (Zuul/Spring Cloud Gateway)

```yaml
# application.yaml for API Gateway
spring:
  cloud:
    gateway:
      routes:
        # User Service Routes
        - id: user-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/v1/auth/**,/api/v1/me/**,/api/v1/organizers/**
          filters:
            - name: JwtFilter
            - name: RequestLogging

        # Event Service Routes
        - id: event-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/v1/events/**,/api/v1/participations/**,/api/v1/volunteers/**,/api/v1/notifications/**
          filters:
            - name: JwtFilter
            - name: RequestLogging

      # Global configuration
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "*"
            allowedMethods: GET,POST,PUT,PATCH,DELETE
            allowedHeaders: "*"
            allowCredentials: false
```

---

## Key Implementation Notes

1. **Authentication**: Use `Authentication` object from Spring Security to get user ID
2. **Authorization**: Use `@PreAuthorize` for role-based access control
3. **Validation**: Use `@Valid` on request DTOs
4. **Exception Handling**: Global exception handler converts all exceptions to standard format
5. **Pagination**: Always return `PaginatedResponse<T>` for list endpoints
6. **Status Codes**: Use appropriate HTTP status codes (201 for creation, 204 for deletion, etc.)
7. **Timestamps**: Use ISO 8601 format for date/time parameters

---

## Example Service Layer (AuthService)

```java
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    public AuthResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered");
        }
        
        // Create user with encrypted password
        User user = User.builder()
            .email(request.getEmail())
            .phone(request.getPhone())
            .fullName(request.getFullName())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(UserRole.valueOf(request.getRole()))
            .status(UserStatus.ACTIVE)
            .build();
        
        userRepository.save(user);
        
        // Create profile based on role
        if (request.getRole().equals("VOLUNTEER")) {
            createVolunteerProfile(user, request.getProfile());
        }
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getRole().name());
        RefreshToken refreshToken = createRefreshToken(user);
        
        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getRole().name());
        RefreshToken refreshToken = createRefreshToken(user);
        
        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }
}
```

These implementations follow the exact API specification with proper validation, error handling, and status codes.
