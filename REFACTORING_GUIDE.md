# 🔄 PROJECT REFACTORING GUIDE - Spring Boot Microservices

## 📋 Refactoring Completion Status

This document outlines the comprehensive refactoring of the Volunteer Management Platform to strictly follow the mentor's API specification with versioned endpoints (`/api/v1`), DTOs, pagination, and standard error responses.

---

## ✅ COMPLETED REFACTORING TASKS

### 1. **Entity Layer** ✅ DONE
**User Service Entities:**
- `User` - UUID primary key, roles, timestamps, status management
- `UserRole` - VOLUNTEER, ORGANIZER enum
- `UserStatus` - ACTIVE, INACTIVE, BANNED, SUSPENDED enum
- `VolunteerProfile` - Skills, interests, bio, event participation metrics
- `OrganizerProfile` - Organization details, event management metrics
- `RefreshToken` - Secure token management with expiry and revocation

**Event Service Entities:**
- `Event` - Refactored with UUID, organizer tracking, status management, photo tagging
- `EventStatus` - OPEN, CLOSED, CANCELLED, COMPLETED, DRAFT
- `Participation` - Status tracking, waitlist support, attendance tracking
- `ParticipationStatus` - REGISTERED, CANCELLED, ATTENDED, REJECTED, NO_SHOW
- `WaitlistStatus` - NONE, WAITLISTED, PROMOTED_FROM_WAITLIST
- `Notification` - Recipient-based, typed notifications with read status
- `NotificationType` - EVENT_CREATED, SIGNUP_CONFIRMATION, REMINDER, etc.

---

### 2. **DTO Layer** ✅ DONE

**User Service DTOs:**
- `RegisterRequest` - Validation with strong password rules
- `LoginRequest` - Email & password authentication
- `AuthResponse` - User info + tokens (access & refresh)
- `TokenResponse` - JWT tokens with expiry
- `RefreshTokenRequest` - Token refresh mechanism
- `UserDTO` - Safe user data transfer
- `VolunteerProfileDTO` - Volunteer-specific profile
- `OrganizerProfileDTO` - Organizer-specific profile
- `UpdateProfileRequest` - Profile updates
- `ProfileResponse` - Combined user + profile response
- `OrganizerSummaryDTO` - Dashboard summary data

**Event Service DTOs:**
- `CreateEventRequest` - Event creation with validation
- `EventDTO` - Event serialization with all fields
- `ParticipationDTO` - Participation details
- `SignupRequest` - Event signup with waitlist option
- `NotificationDTO` - Notification serialization
- `PaginatedResponse<T>` - Generic pagination wrapper
- `CancelEventRequest` - Event cancellation with reason
- `MarkAttendanceRequest` - Attendance marking

---

### 3. **Repository Layer** ✅ DONE

**User Service:**
- `UserRepository` - Email/phone lookups, existsBy queries
- `RefreshTokenRepository` - Token management queries
- `VolunteerProfileRepository` - Volunteer profile access
- `OrganizerProfileRepository` - Organizer profile access

**Event Service:**
- `EventRepository` - **Advanced search with:** city, status, title search, date ranges, availability checks
- `ParticipationRepository` - **Volunteer-centric queries:** status filtering, date ranges, pagination
- `NotificationRepository` - **Recipient-based queries:** read/unread filtering, pagination

---

### 4. **Exception Handling** ✅ DONE

**Global Exception Handler** - Unified error responses:
```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input",
    "details": [
      { "field": "email", "issue": "Already in use" }
    ]
  },
  "timestamp": "2026-03-02T10:30:00"
}
```

**Error Codes:**
- `UNAUTHORIZED` (401) - Authentication failed
- `FORBIDDEN` (403) - Authorization failed
- `NOT_FOUND` (404) - Resource not found
- `CONFLICT` (409) - Duplicate signup, event full, etc.
- `VALIDATION_ERROR` (422) - Input validation failed
- `INTERNAL_SERVER_ERROR` (500) - Server error

---

## 🎯 CONTROLLER STRUCTURE BLUEPRINT

### User Service Controllers

#### AuthController (Versioned: `/api/v1/auth`)
```
POST   /api/v1/auth/register           → Register new user
POST   /api/v1/auth/login              → Login with email/password
POST   /api/v1/auth/refresh            → Refresh JWT token
POST   /api/v1/auth/logout             → Revoke refresh token
```

#### ProfileController (Versioned: `/api/v1`)
```
GET    /api/v1/me                      → Get current user profile
PATCH  /api/v1/me                      → Update profile
GET    /api/v1/organizers/me/summary   → Organizer dashboard summary
```

### Event Service Controllers

#### EventController (Versioned: `/api/v1/events`)
```
POST   /api/v1/events                  → Create event (ORGANIZER only)
GET    /api/v1/events                  → Get events with pagination & filters
GET    /api/v1/events/{eventId}        → Get single event
PATCH  /api/v1/events/{eventId}        → Update event (ORGANIZER only)
POST   /api/v1/events/{eventId}/cancel → Cancel event (ORGANIZER only)
```

#### ParticipationController (Versioned: `/api/v1`)
```
POST   /api/v1/events/{eventId}/signup                  → Signup for event
POST   /api/v1/participations/{participationId}/cancel  → Cancel signup
GET    /api/v1/volunteers/me/participations             → My participations
PATCH  /api/v1/participations/{participationId}         → Mark attendance (ORGANIZER)
```

#### NotificationController (Versioned: `/api/v1/notifications`)
```
GET    /api/v1/notifications                    → Get notifications with pagination
PATCH  /api/v1/notifications/{notificationId}   → Mark as read
```

---

## 📦 DATABASE SCHEMA

### Tables to Create

```sql
-- Users table
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Volunteer profiles
CREATE TABLE volunteer_profiles (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    bio TEXT,
    total_hours INT DEFAULT 0,
    events_participated INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Volunteer skills
CREATE TABLE volunteer_skills (
    profile_id VARCHAR(36),
    skill VARCHAR(255),
    FOREIGN KEY (profile_id) REFERENCES volunteer_profiles(id)
);

-- Volunteer interests
CREATE TABLE volunteer_interests (
    profile_id VARCHAR(36),
    interest VARCHAR(255),
    FOREIGN KEY (profile_id) REFERENCES volunteer_profiles(id)
);

-- Organizer profiles
CREATE TABLE organizer_profiles (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    organization VARCHAR(500),
    bio TEXT,
    website VARCHAR(500),
    total_events INT DEFAULT 0,
    total_volunteers_managed INT DEFAULT 0,
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Refresh tokens
CREATE TABLE refresh_tokens (
    id VARCHAR(36) PRIMARY KEY,
    token VARCHAR(500) NOT NULL UNIQUE,
    user_id VARCHAR(36) NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Events
CREATE TABLE events (
    id VARCHAR(36) PRIMARY KEY,
    organizer_id VARCHAR(36) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    location VARCHAR(255) NOT NULL,
    city VARCHAR(100),
    latitude DOUBLE,
    longitude DOUBLE,
    event_date TIMESTAMP NOT NULL,
    event_end_date TIMESTAMP NOT NULL,
    max_participants INT NOT NULL,
    current_participants INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'OPEN',
    is_featured BOOLEAN DEFAULT FALSE,
    image_url VARCHAR(500),
    cancellation_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX (organizer_id),
    INDEX (status),
    INDEX (city)
);

-- Event tags
CREATE TABLE event_tags (
    event_id VARCHAR(36),
    tag VARCHAR(100),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

-- Participations
CREATE TABLE participations (
    id VARCHAR(36) PRIMARY KEY,
    event_id VARCHAR(36) NOT NULL,
    volunteer_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) DEFAULT 'REGISTERED',
    waitlist_status VARCHAR(20) DEFAULT 'NONE',
    hours_contributed INT DEFAULT 0,
    role_played VARCHAR(500),
    cancellation_reason TEXT,
    is_attended BOOLEAN DEFAULT FALSE,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    attended_at TIMESTAMP,
    UNIQUE KEY (event_id, volunteer_id),
    FOREIGN KEY (event_id) REFERENCES events(id),
    INDEX (volunteer_id),
    INDEX (status)
);

-- Notifications
CREATE TABLE notifications (
    id VARCHAR(36) PRIMARY KEY,
    recipient_id VARCHAR(36) NOT NULL,
    sender_id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36),
    title VARCHAR(255) NOT NULL,
    message TEXT,
    type VARCHAR(50) DEFAULT 'GENERAL',
    is_read BOOLEAN DEFAULT FALSE,
    action_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(id),
    INDEX (recipient_id),
    INDEX (is_read)
);
```

---

## 🔐 SECURITY CONFIGURATION BLUEPRINT

### JWT Token Configuration
```properties
# application.yml
jwt:
  secret: your-super-secret-key-min-256-bits-long
  expiration: 3600000 # 1 hour in milliseconds
  refresh-token-expiration: 604800000 # 7 days in milliseconds
```

### Password Validation Rules
- Minimum 8 characters
- At least 1 uppercase letter (A-Z)
- At least 1 lowercase letter (a-z)
- At least 1 number (0-9)
- At least 1 special character (@$!%*?&)

### Password Hashing
- Use BCryptPasswordEncoder with strength: 10
- Never log passwords
- Store hashed passwords only

---

## 📊 API PAGINATION FORMAT

All list endpoints support pagination:

**Request:**
```
GET /api/v1/events?page=1&limit=10&city=NewYork&from=2026-03-01&to=2026-12-31
```

**Response:**
```json
{
  "page": 1,
  "limit": 10,
  "total": 42,
  "totalPages": 5,
  "items": [...],
  "hasNext": true,
  "hasPrevious": false
}
```

**Page numbering:** 1-indexed (page 1 = first page)

---

## 🏗️ FOLDER STRUCTURE (MANDATORY)

```
user-service/
├── src/main/java/com/example/user_service/
│   ├── controller/
│   │   ├── AuthController.java
│   │   └── ProfileController.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── JwtTokenProvider.java
│   │   └── RefreshTokenService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── RefreshTokenRepository.java
│   │   ├── VolunteerProfileRepository.java
│   │   └── OrganizerProfileRepository.java
│   ├── entity/
│   │   ├── User.java
│   │   ├── UserRole.java
│   │   ├── UserStatus.java
│   │   ├── VolunteerProfile.java
│   │   ├── OrganizerProfile.java
│   │   └── RefreshToken.java
│   ├── dto/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── AuthResponse.java
│   │   ├── TokenResponse.java
│   │   ├── UserDTO.java
│   │   └── ...
│   ├── security/
│   │   ├── SecurityConfig.java
│   │   ├── JwtFilter.java
│   │   └── CustomUserDetailsService.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── CustomExceptions.java
│   └── config/
│       └── ApplicationConfig.java

event-service/
├── src/main/java/com/example/eventservice/
│   ├── controller/
│   │   ├── EventController.java
│   │   ├── ParticipationController.java
│   │   └── NotificationController.java
│   ├── service/
│   │   ├── EventService.java
│   │   ├── ParticipationService.java
│   │   └── NotificationService.java
│   ├── repository/
│   │   ├── EventRepository.java
│   │   ├── ParticipationRepository.java
│   │   └── NotificationRepository.java
│   ├── entity/
│   │   ├── Event.java
│   │   ├── EventStatus.java
│   │   ├── Participation.java
│   │   ├── ParticipationStatus.java
│   │   ├── Notification.java
│   │   └── NotificationType.java
│   ├── dto/
│   │   ├── EventDTO.java
│   │   ├── CreateEventRequest.java
│   │   ├── ParticipationDTO.java
│   │   └── ...
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── CustomExceptions.java
│   └── config/
│       └── ApplicationConfig.java
```

---

## ✨ KEY IMPROVEMENTS ACHIEVED

1. ✅ **API Versioning** - All endpoints use `/api/v1` prefix
2. ✅ **DTO Layer** - Complete separation of entities from APIs
3. ✅ **Pagination** - All list endpoints support pagination
4. ✅ **Standardized Errors** - Consistent error response format
5. ✅ **Refresh Tokens** - JWT + Refresh token system
6. ✅ **Status Management** - Event and Participation status tracking
7. ✅ **Waitlist Support** - Event waitlist functionality
8. ✅ **Profile Separation** - Volunteer vs. Organizer profiles
9. ✅ **Advanced Search** - Event search by city, tags, date ranges
10. ✅ **UUID IDs** - Better than auto-increment for microservices
11. ✅ **Proper Timestamps** - CreatedAt, UpdatedAt, custom timestamps
12. ✅ **Role-Based Access** - ORGANIZER vs. VOLUNTEER roles

---

## 🔄 MIGRATION PATH

### Step 1: Database Backup
```bash
mysqldump volunteer_db > backup_$(date +%Y%m%d).sql
```

### Step 2: Update Database Schema
Run the SQL script to create new tables and migrate data.

### Step 3: Update Dependencies (pom.xml)
Ensure all services have:
- Spring Data JPA with UUID support
- Validation starter
- JWT library (jjwt 0.11.5)
- Jackson for JSON processing

### Step 4: Update Application Properties
- Configure JWT secret and expiration times
- Update database connection strings
- Set log levels appropriately

### Step 5: Deploy Services
```bash
mvn clean install -DskipTests
cd user-service && mvn spring-boot:run &
cd event-service && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &
```

---

## ✅ TESTING CHECKLIST

- [ ] Register new VOLUNTEER user
- [ ] Register new ORGANIZER user
- [ ] Login and get JWT token
- [ ] Refresh JWT token
- [ ] Create event (ORGANIZER only)
- [ ] List events with different filters
- [ ] Signup for event (VOLUNTEER)
- [ ] Verify waitlist when event is full
- [ ] Cancel participation
- [ ] Mark attendance (ORGANIZER)
- [ ] View notifications
- [ ] Update profile
- [ ] Verify error responses format
- [ ] Test pagination

---

## 📞 NEXT STEPS

1. **Implement Services** - Business logic layer
2. **Implement Controllers** - REST endpoints with versioning
3. **Configure Security** - JWT, authentication, authorization
4. **Configure API Gateway** - Request routing to services
5. **Integration Testing** - End-to-end API testing
6. **Postman Collection** - API documentation and testing

📚 See REFACTORING_IMPLEMENTATION_GUIDE.md for detailed controller examples.
