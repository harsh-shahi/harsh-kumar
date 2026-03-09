# Implementation Guide & Refactoring Summary

## Project Structure

```
Web-Platform-for-Volunteer-Management-and-Outreach/
├── user-service/
│   └── src/main/java/com/example/user_service/
│       ├── controller/
│       │   ├── AuthController.java          ✅ REFACTORED
│       │   └── ProfileController.java       ✅ CREATED
│       ├── service/
│       │   ├── AuthService.java             ❌ TODO
│       │   └── ProfileService.java          ❌ TODO
│       ├── entity/
│       │   ├── User.java
│       │   ├── VolunteerProfile.java
│       │   ├── OrganizerProfile.java
│       │   ├── RefreshToken.java
│       │   ├── UserRole.java
│       │   └── UserStatus.java
│       ├── dto/
│       │   ├── RegisterRequest.java         ✅ CREATED
│       │   ├── LoginRequest.java            ✅ CREATED
│       │   ├── AuthResponse.java            ✅ CREATED
│       │   ├── RefreshTokenRequest.java     ✅ CREATED
│       │   ├── RefreshTokenResponse.java    ✅ CREATED
│       │   ├── UpdateProfileRequest.java    ✅ CREATED
│       │   ├── ProfileResponse.java         ✅ CREATED
│       │   ├── OrganizerSummaryResponse.java ✅ CREATED
│       │   ├── UserDTO.java
│       │   ├── VolunteerProfileDTO.java
│       │   └── OrganizerProfileDTO.java
│       ├── repository/
│       │   ├── UserRepository.java
│       │   ├── VolunteerProfileRepository.java
│       │   ├── OrganizerProfileRepository.java
│       │   └── RefreshTokenRepository.java
│       └── security/
│           ├── JwtTokenProvider.java        ❌ TODO
│           ├── JwtAuthenticationFilter.java ❌ TODO
│           └── SecurityConfig.java          ❌ TODO
│
├── event-service/
│   └── src/main/java/com/example/eventservice/
│       ├── controller/
│       │   ├── EventController.java         ✅ REFACTORED
│       │   ├── ParticipationController.java ✅ REFACTORED
│       │   └── NotificationController.java  ✅ REFACTORED
│       ├── service/
│       │   ├── EventService.java            ❌ TODO (refactor)
│       │   ├── ParticipationService.java    ❌ TODO (refactor)
│       │   └── NotificationService.java     ❌ TODO (refactor)
│       ├── entity/
│       │   ├── Event.java
│       │   ├── Participation.java
│       │   ├── Notification.java
│       │   ├── EventStatus.java
│       │   ├── ParticipationStatus.java
│       │   ├── NotificationType.java
│       │   └── WaitlistStatus.java
│       ├── dto/
│       │   ├── CreateEventRequest.java      ✅ CREATED
│       │   ├── UpdateEventRequest.java      ✅ CREATED
│       │   ├── CancelEventRequest.java      ✅ CREATED
│       │   ├── EventDTO.java
│       │   ├── EventDetailsResponse.java    ✅ CREATED
│       │   ├── EventListResponse.java       ✅ CREATED
│       │   ├── EventVolunteersResponse.java ✅ CREATED
│       │   ├── SignupEventRequest.java      ✅ CREATED
│       │   ├── CancelParticipationRequest.java ✅ CREATED
│       │   ├── UpdateParticipationRequest.java ✅ CREATED
│       │   ├── ParticipationDTO.java
│       │   ├── ParticipationHistoryResponse.java ✅ CREATED
│       │   ├── NotificationDTO.java
│       │   ├── NotificationListResponse.java ✅ CREATED
│       │   └── MarkNotificationReadRequest.java ✅ CREATED
│       ├── repository/
│       │   ├── EventRepository.java
│       │   ├── ParticipationRepository.java
│       │   └── NotificationRepository.java
│       └── exception/
│           ├── GlobalExceptionHandler.java
│           ├── EventNotFoundException.java
│           ├── ParticipationException.java
│           └── UnauthorizedException.java
│
├── API_DOCUMENTATION.md                     ✅ CREATED
├── DATA_MODELS_AND_DTOS.md                 ✅ CREATED
└── IMPLEMENTATION_CHECKLIST.md             ✅ THIS FILE
```

---

## API Endpoint Summary

### ✅ COMPLETED: Controller Structure

#### User Service (Port 8081)

**AuthController** - `/api/v1/auth`
- ✅ POST `/register` - Register new user
- ✅ POST `/login` - Authenticate user
- ✅ POST `/refresh` - Refresh access token
- ✅ POST `/logout` - Logout user

**ProfileController** - `/api/v1`
- ✅ GET `/me` - Get current user profile
- ✅ PATCH `/me` - Update current user profile
- ✅ GET `/organizers/me/summary` - Organizer dashboard

#### Event Service (Port 8082)

**EventController** - `/api/v1/events`
- ✅ POST `/` - Create event
- ✅ GET `/` - List events with filters
- ✅ GET `/{eventId}` - Get event details
- ✅ PATCH `/{eventId}` - Update event
- ✅ POST `/{eventId}/cancel` - Cancel event
- ✅ GET `/{eventId}/volunteers` - Get event volunteers

**ParticipationController** - `/api/v1`
- ✅ POST `/events/{eventId}/signup` - Sign up for event
- ✅ POST `/participations/{participationId}/cancel` - Cancel participation
- ✅ GET `/volunteers/me/participations` - Get participation history
- ✅ PATCH `/participations/{participationId}` - Update participation

**NotificationController** - `/api/v1/notifications`
- ✅ GET `/` - List notifications
- ✅ PATCH `/{notificationId}` - Mark notification read

---

## ❌ TODO: Implementation Tasks

### Phase 1: Authentication & Security (HIGH PRIORITY)

- [ ] **JwtTokenProvider** - Generate and validate JWT tokens
  - Generate access tokens (15 minutes expiry)
  - Generate refresh tokens (7 days expiry)
  - Validate tokens
  - Extract claims

- [ ] **SecurityConfig** - Configure Spring Security
  - Enable JWT filter
  - Configure CORS
  - Disable CSRF for API endpoints
  - Set up authentication provider

- [ ] **JwtAuthenticationFilter** - Filter for request authentication
  - Extract token from Authorization header
  - Validate token
  - Set authentication context

- [ ] **AuthService** - Authentication business logic
  - Registration (with profile creation)
  - Login (generate tokens)
  - Refresh token logic
  - Logout (invalidate refresh tokens)
  - Password hashing (bcrypt)

### Phase 2: User & Profile Services (HIGH PRIORITY)

- [ ] **ProfileService** - Profile management
  - Get current user profile (detect role: VOLUNTEER or ORGANIZER)
  - Update user and profile details
  - Get organizer summary (active events, total volunteers)

- [ ] **UserRepository queries**
  - Find by email
  - Find by ID with profiles

- [ ] **Profile DTOs validation**
  - Update VolunteerProfileDTO fields matching spec
  - Update OrganizerProfileDTO fields matching spec

### Phase 3: Event Service Implementation (HIGH PRIORITY)

- [ ] **EventService refactor**
  - Create event (validate organizer role)
  - List events (pagination + filters: city, tags, date range, search)
  - Get event details (with organizer info)
  - Update event (only organizer can update own events)
  - Cancel event (set status, notify volunteers)
  - Get event volunteers for organizer

- [ ] **Event filtering logic**
  - Date range: startTime >= from AND startTime <= to
  - City: location.city contains value
  - Tags: event.tags contains any requested tag
  - Search: title or description contains query
  - Available only: spotsFilled < requiredVolunteers

### Phase 4: Participation Service (MEDIUM PRIORITY)

- [ ] **ParticipationService refactor**
  - Sign up for event
    - Check event exists and is published
    - Check spots available
    - Check volunteer not already signed up
    - Create participation (initial status: CONFIRMED or WAITLISTED)
    - Trigger notification to organizer
  
  - Cancel participation
    - Check participation exists and belongs to user
    - Set status to CANCELLED
    - Record cancellation timestamp and reason
    - Trigger notification to organizer
  
  - Get volunteer's participation history
    - Filter by status
    - Paginate
    - Order by most recent
  
  - Update participation (for organizer)
    - Mark status to ATTENDED/CANCELLED
    - Update rolePlayed field

- [ ] **Participation validation rules**
  - Prevent duplicate signups
  - Check event capacity
  - Check event not cancelled/completed
  - Return appropriate error messages

### Phase 5: Notification Service (MEDIUM PRIORITY)

- [ ] **NotificationService refactor**
  - Create notification
    - For signup: notify event organizer
    - For cancellation: notify event organizer
  
  - Get notifications for user
    - Paginate
    - Filter by read status
    - Order by creation date descending
  
  - Mark notification as read/unread

- [ ] **Notification types**
  - VOLUNTEER_SIGNED_UP
  - VOLUNTEER_CANCELLED
  - EVENT_UPDATED
  - EVENT_CANCELLED

### Phase 6: Error Handling & Validation (MEDIUM PRIORITY)

- [ ] **Custom exceptions**
  - EventNotFoundException
  - ParticipationException
  - UnauthorizedException
  - ValidationException

- [ ] **Global exception handler**
  - Standardized error response format
  - HTTP status codes
  - Error codes and messages

- [ ] **Input validation**
  - Request validation annotations (@NotNull, @NotBlank, etc)
  - ConstraintViolationException handling

### Phase 7: Database & Repositories (MEDIUM PRIORITY)

- [ ] **EventRepository queries**
  - Find by organizer
  - Find by status
  - Find with pagination and filters
  - Count by organizer
  - Find by tags

- [ ] **ParticipationRepository queries**
  - Find by event and volunteer
  - Find by volunteer with pagination
  - Find by event with pagination
  - Check duplicate signup

- [ ] **NotificationRepository queries**
  - Find by user
  - Find by user unread
  - Find with pagination

- [ ] **Indexes for performance**
  - Event: organizerId, status, startTime
  - Participation: eventId, volunteerId, status
  - Notification: toUserId, read, createdAt

### Phase 8: Testing & Documentation (LOW PRIORITY)

- [ ] **Unit tests**
  - Controller tests
  - Service tests
  - Repository tests

- [ ] **Integration tests**
  - Full flow tests (register → login → create event → signup)

- [ ] **Postman collection**
  - Update with all new endpoints
  - Add examples
  - Add test scenarios

---

## Configuration Updates Needed

### application.yml (both services)

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false

  # JWT Configuration
  jwt:
    secret: your-secret-key-min-256-bits
    expiration: 900000 # 15 minutes
    refresh-expiration: 604800000 # 7 days

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

---

## Implementation Order

1. **Security Setup** (AuthService + Filters) - Required for all other endpoints
2. **Profile Service** - Needed for user context
3. **Event Service** - CRUD operations
4. **Participation Service** - Signup/cancel logic
5. **Notification Service** - Event notifications
6. **Error Handling** - Global exception handler
7. **Testing** - Unit and integration tests

---

## Data Requirements

### Event Status Enum
- DRAFT
- PUBLISHED
- CANCELLED
- COMPLETED

### Participation Status Enum
- CONFIRMED
- WAITLISTED
- ATTENDED
- CANCELLED

### Notification Type Enum
- VOLUNTEER_SIGNED_UP
- VOLUNTEER_CANCELLED
- EVENT_UPDATED
- EVENT_CANCELLED

### User Role Enum
- VOLUNTEER
- ORGANIZER

### User Status Enum
- ACTIVE
- INACTIVE
- SUSPENDED

---

## Key Implementation Notes

1. **JWT Security**
   - Access token: 15 minutes (short-lived)
   - Refresh token: 7 days (longer-lived)
   - Store refresh tokens in database for revocation

2. **Authorization**
   - Check user role before allowing organizer-only operations
   - Ensure users can only modify their own data
   - Organizers can only manage their own events

3. **Pagination**
   - Default limit: 10 items
   - Default page: 1
   - Total count required in response

4. **Notifications**
   - Create notification whenever volunteer signs up or cancels
   - Push to organizer of the event
   - Store in database for history

5. **Event Capacity**
   - Track spotsFilled vs requiredVolunteers
   - Reject signup if spots full
   - Support waitlist if desired

6. **Validation**
   - Email format validation
   - Password strength requirements
   - Date/time validation (end > start)
   - Phone number format

---

## Next Steps

1. Create AuthService with JWT token generation
2. Implement SecurityConfig with JWT filter
3. Complete ProfileService implementation
4. Refactor EventService to match spec
5. Refactor ParticipationService to match spec
6. Refactor NotificationService to match spec
7. Add comprehensive error handling
8. Write tests
9. Update Postman collection
10. Deploy and test all endpoints

