# Quick Reference Guide

## 📍 API Endpoints Quick Map

### Authentication (User Service - Port 8081)
```
POST   /api/v1/auth/register       → Create new user (VOLUNTEER/ORGANIZER)
POST   /api/v1/auth/login          → Login user
POST   /api/v1/auth/refresh        → Get new access token
POST   /api/v1/auth/logout         → Logout user
```

### User Profile (User Service - Port 8081)
```
GET    /api/v1/me                  → Get my profile
PATCH  /api/v1/me                  → Update my profile
GET    /api/v1/organizers/me/summary → Organizer dashboard
```

### Events (Event Service - Port 8082)
```
POST   /api/v1/events              → Create event (organizer)
GET    /api/v1/events              → List all events
GET    /api/v1/events/{eventId}    → Get event details
PATCH  /api/v1/events/{eventId}    → Update event (organizer)
POST   /api/v1/events/{eventId}/cancel → Cancel event (organizer)
GET    /api/v1/events/{eventId}/volunteers → Get event volunteers (organizer)
```

### Participation (Event Service - Port 8082)
```
POST   /api/v1/events/{eventId}/signup → Sign up for event
POST   /api/v1/participations/{id}/cancel → Cancel participation
GET    /api/v1/volunteers/me/participations → My participation history
PATCH  /api/v1/participations/{id} → Update participation (organizer)
```

### Notifications (Event Service - Port 8082)
```
GET    /api/v1/notifications       → Get my notifications
PATCH  /api/v1/notifications/{id}  → Mark notification read
```

---

## 🎯 Request/Response Templates

### Register Request
```json
POST /api/v1/auth/register
{
  "role": "VOLUNTEER|ORGANIZER",
  "email": "user@example.com",
  "phone": "+1234567890",
  "fullName": "John Doe",
  "password": "SecurePass@123",
  "profile": {
    "bio": "...",
    "skills": ["skill1"],
    "interests": ["interest1"]
  }
}
```

### Register Response
```json
HTTP 201 Created
{
  "user": {
    "id": "usr_123",
    "role": "VOLUNTEER",
    "email": "user@example.com",
    "fullName": "John Doe",
    "status": "ACTIVE"
  },
  "tokens": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "rfr_abc..."
  }
}
```

### Create Event Request
```json
POST /api/v1/events
Authorization: Bearer <accessToken>
{
  "title": "Park Cleanup",
  "description": "Help clean the park",
  "location": {
    "name": "Central Park",
    "address": "123 Park Rd",
    "lat": 33.15,
    "lng": -96.823
  },
  "startTime": "2026-03-12T15:00:00Z",
  "endTime": "2026-03-12T18:00:00Z",
  "requiredVolunteers": 25,
  "tags": ["Environment", "Outdoor"]
}
```

### List Events Query
```
GET /api/v1/events?page=1&limit=10&city=Frisco&tags=Environment&availableOnly=true
```

### Sign Up Event Request
```json
POST /api/v1/events/{eventId}/signup
Authorization: Bearer <accessToken>
{
  "rolePreference": "Cleaner",
  "notes": "I can bring supplies"
}
```

---

## 🔑 Authentication

**All requests require Authorization header (except auth endpoints):**
```
Authorization: Bearer <jwt_access_token>
```

**Token types:**
- `accessToken` - Short-lived (15 minutes)
- `refreshToken` - Long-lived (7 days), stored securely

**To refresh:**
```json
POST /api/v1/auth/refresh
{
  "refreshToken": "rfr_abc123..."
}
```

---

## 🎪 Pagination

**Standard pagination query parameters:**
```
?page=1&limit=10
```

**Response structure:**
```json
{
  "page": 1,
  "limit": 10,
  "total": 42,
  "items": [...]
}
```

---

## 📋 Filters & Query Params

### List Events
```
?from=2026-02-01T00:00:00Z
?to=2026-03-31T23:59:59Z
?city=Frisco
?tags=Environment,Outdoor
?q=cleanup
?availableOnly=true
?page=1&limit=10
```

### Participation History
```
?status=CONFIRMED,ATTENDED
?from=2026-02-01T00:00:00Z
?to=2026-03-31T23:59:59Z
?page=1&limit=10
```

### Notifications
```
?read=false
?page=1&limit=10
```

---

## 🏛️ Status Values

### Event Status
- `DRAFT` - Not yet published
- `PUBLISHED` - Available for signup
- `CANCELLED` - Event cancelled
- `COMPLETED` - Event finished

### Participation Status
- `CONFIRMED` - Volunteer confirmed
- `WAITLISTED` - On waitlist
- `ATTENDED` - Attended event
- `CANCELLED` - Cancelled participation

### User Status
- `ACTIVE` - User active
- `INACTIVE` - User inactive
- `SUSPENDED` - User suspended

---

## 📦 Locations

### User Service Files
```
user-service/src/main/java/com/example/user_service/
├── controller/
│   ├── AuthController.java
│   └── ProfileController.java
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── AuthResponse.java
│   ├── RefreshTokenRequest/Response.java
│   ├── UpdateProfileRequest.java
│   ├── ProfileResponse.java
│   └── OrganizerSummaryResponse.java
├── entity/
│   ├── User.java
│   ├── VolunteerProfile.java
│   ├── OrganizerProfile.java
│   ├── RefreshToken.java
│   ├── UserRole.java
│   └── UserStatus.java
├── repository/
│   ├── UserRepository.java
│   ├── VolunteerProfileRepository.java
│   ├── OrganizerProfileRepository.java
│   └── RefreshTokenRepository.java
└── service/
    ├── AuthService.java (TODO)
    └── ProfileService.java (TODO)
```

### Event Service Files
```
event-service/src/main/java/com/example/eventservice/
├── controller/
│   ├── EventController.java
│   ├── ParticipationController.java
│   └── NotificationController.java
├── dto/
│   ├── CreateEventRequest.java
│   ├── UpdateEventRequest.java
│   ├── CancelEventRequest.java
│   ├── EventDetailsResponse.java
│   ├── EventListResponse.java
│   ├── EventVolunteersResponse.java
│   ├── SignupEventRequest.java
│   ├── CancelParticipationRequest.java
│   ├── UpdateParticipationRequest.java
│   ├── ParticipationHistoryResponse.java
│   ├── NotificationListResponse.java
│   └── MarkNotificationReadRequest.java
├── entity/
│   ├── Event.java
│   ├── Participation.java
│   ├── Notification.java
│   ├── EventStatus.java
│   ├── ParticipationStatus.java
│   ├── NotificationType.java
│   └── WaitlistStatus.java
├── repository/
│   ├── EventRepository.java
│   ├── ParticipationRepository.java
│   └── NotificationRepository.java
└── service/
    ├── EventService.java (TODO refactor)
    ├── ParticipationService.java (TODO refactor)
    └── NotificationService.java (TODO refactor)
```

---

## ✨ Error Response Format

All errors follow this format:
```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable message",
    "details": []
  },
  "timestamp": "2026-02-25T10:10:12Z"
}
```

**Common Error Codes:**
- `NOT_FOUND` - Resource not found (404)
- `UNAUTHORIZED` - Not authenticated (401)  
- `FORBIDDEN` - Not authorized (403)
- `VALIDATION_ERROR` - Invalid input (422)
- `CONFLICT` - Duplicate/conflict (409)
- `INTERNAL_SERVER_ERROR` - Server error (500)

---

## 🧪 Testing Workflow (Postman)

1. **Register**
   - POST /api/v1/auth/register
   - Save accessToken & refreshToken

2. **Create Event**
   - POST /api/v1/events (with Authorization header)

3. **List Events**
   - GET /api/v1/events

4. **Sign Up**
   - POST /api/v1/events/{eventId}/signup (with Authorization header)

5. **View Participation**
   - GET /api/v1/volunteers/me/participations (with Authorization header)

6. **Get Notifications**
   - GET /api/v1/notifications (with Authorization header)

---

## ⚡ Quick Commands

### Get access token from refresh
```bash
curl -X POST http://localhost:8081/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"rfr_abc123..."}'
```

### Create event (organizer)
```bash
curl -X POST http://localhost:8082/api/v1/events \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Park Cleanup","..."}'
```

### Sign up for event
```bash
curl -X POST http://localhost:8082/api/v1/events/{eventId}/signup \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"rolePreference":"Cleaner"}'
```

---

## 📚 Documentation Files

1. **API_DOCUMENTATION.md** - Full endpoint specifications
2. **DATA_MODELS_AND_DTOS.md** - Complete data structures
3. **IMPLEMENTATION_CHECKLIST.md** - Implementation tasks
4. **REFACTORING_COMPLETE.md** - Summary of changes
5. **QUICK_REFERENCE.md** - This file!

---

**Last Updated:** March 5, 2026
**Status:** ✅ Ready for Implementation

