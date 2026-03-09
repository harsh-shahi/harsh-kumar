# DTOs and Data Structures

## Request DTOs

### Authentication Requests

#### RegisterRequest
```json
{
  "role": "VOLUNTEER|ORGANIZER",
  "email": "string",
  "phone": "string",
  "fullName": "string",
  "password": "string",
  "profile": {
    "bio": "string",
    "skills": ["string"],
    "interests": ["string"],
    "organizationName": "string",
    "website": "string",
    "address": {
      "line1": "string",
      "city": "string",
      "state": "string",
      "zip": "string",
      "country": "string"
    }
  }
}
```

#### LoginRequest
```json
{
  "email": "string",
  "password": "string"
}
```

#### RefreshTokenRequest
```json
{
  "refreshToken": "string"
}
```

### Profile Requests

#### UpdateProfileRequest
```json
{
  "fullName": "string",
  "phone": "string",
  "profile": {
    "bio": "string",
    "skills": ["string"],
    "interests": ["string"],
    "organizationName": "string",
    "website": "string",
    "availability": {
      "days": ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
      "timeWindows": [
        {
          "start": "09:00",
          "end": "14:00"
        }
      ],
      "timezone": "string"
    },
    "address": {
      "line1": "string",
      "city": "string",
      "state": "string",
      "zip": "string",
      "country": "string"
    }
  }
}
```

### Event Requests

#### CreateEventRequest
```json
{
  "title": "string",
  "description": "string",
  "location": {
    "name": "string",
    "address": "string",
    "lat": "number",
    "lng": "number"
  },
  "startTime": "ISO-8601 datetime",
  "endTime": "ISO-8601 datetime",
  "requiredVolunteers": "number",
  "tags": ["string"]
}
```

#### UpdateEventRequest
```json
{
  "title": "string",
  "description": "string",
  "requiredVolunteers": "number",
  "status": "PUBLISHED|CANCELLED|DRAFT|COMPLETED"
}
```

#### CancelEventRequest
```json
{
  "reason": "string"
}
```

### Participation Requests

#### SignupEventRequest
```json
{
  "rolePreference": "string",
  "notes": "string"
}
```

#### CancelParticipationRequest
```json
{
  "reason": "string"
}
```

#### UpdateParticipationRequest
```json
{
  "status": "ATTENDED|CANCELLED|CONFIRMED|WAITLISTED",
  "rolePlayed": "string"
}
```

### Notification Requests

#### MarkNotificationReadRequest
```json
{
  "read": "boolean"
}
```

---

## Response DTOs

### AuthResponse
```json
{
  "user": {
    "id": "string",
    "role": "VOLUNTEER|ORGANIZER",
    "email": "string",
    "fullName": "string",
    "phone": "string",
    "status": "ACTIVE|INACTIVE|SUSPENDED",
    "createdAt": "ISO-8601 datetime",
    "updatedAt": "ISO-8601 datetime",
    "lastLogin": "ISO-8601 datetime"
  },
  "tokens": {
    "accessToken": "JWT string",
    "refreshToken": "string"
  }
}
```

### RefreshTokenResponse
```json
{
  "accessToken": "JWT string"
}
```

### ProfileResponse
```json
{
  "user": {
    "id": "string",
    "role": "VOLUNTEER|ORGANIZER",
    "email": "string",
    "fullName": "string",
    "phone": "string"
  },
  "profile": {
    // VolunteerProfileDTO or OrganizerProfileDTO
  }
}
```

### OrganizerSummaryResponse
```json
{
  "organizerId": "string",
  "activeEvents": "number",
  "totalVolunteersSignedUp": "number",
  "recentSignups": [
    {
      "eventId": "string",
      "volunteerName": "string",
      "signedUpAt": "ISO-8601 datetime"
    }
  ]
}
```

### Event DTOs

#### EventDTO
```json
{
  "id": "string",
  "organizerId": "string",
  "title": "string",
  "description": "string",
  "location": {
    "name": "string",
    "address": "string",
    "lat": "number",
    "lng": "number"
  },
  "startTime": "ISO-8601 datetime",
  "endTime": "ISO-8601 datetime",
  "requiredVolunteers": "number",
  "spotsFilled": "number",
  "status": "PUBLISHED|DRAFT|CANCELLED|COMPLETED",
  "tags": ["string"],
  "createdAt": "ISO-8601 datetime",
  "updatedAt": "ISO-8601 datetime"
}
```

#### EventDetailsResponse
```json
{
  "event": {
    "eventId": "string",
    "title": "string",
    "description": "string",
    "location": {
      "name": "string",
      "address": "string",
      "lat": "number",
      "lng": "number"
    },
    "startTime": "ISO-8601 datetime",
    "endTime": "ISO-8601 datetime",
    "requiredVolunteers": "number",
    "spotsFilled": "number",
    "status": "string",
    "tags": ["string"],
    "createdAt": "ISO-8601 datetime"
  },
  "organizer": {
    "organizerId": "string",
    "organizationName": "string"
  }
}
```

#### EventListResponse
```json
{
  "page": "number",
  "limit": "number",
  "total": "number",
  "items": [
    {
      "eventId": "string",
      "title": "string",
      "startTime": "ISO-8601 datetime",
      "requiredVolunteers": "number",
      "spotsFilled": "number",
      "status": "string",
      "tags": ["string"]
    }
  ]
}
```

#### EventVolunteersResponse
```json
{
  "eventId": "string",
  "requiredVolunteers": "number",
  "spotsFilled": "number",
  "volunteers": [
    {
      "volunteerId": "string",
      "fullName": "string",
      "status": "CONFIRMED|CANCELLED|ATTENDED|WAITLISTED",
      "signedUpAt": "ISO-8601 datetime"
    }
  ]
}
```

### Participation DTOs

#### ParticipationDTO
```json
{
  "id": "string",
  "participationId": "string",
  "eventId": "string",
  "volunteerId": "string",
  "status": "CONFIRMED|CANCELLED|ATTENDED|WAITLISTED",
  "rolePlayed": "string",
  "signedUpAt": "ISO-8601 datetime",
  "cancelledAt": "ISO-8601 datetime",
  "cancelReason": "string"
}
```

#### ParticipationHistoryResponse
```json
{
  "page": "number",
  "limit": "number",
  "total": "number",
  "items": [
    {
      "participationId": "string",
      "eventId": "string",
      "eventTitle": "string",
      "date": "ISO date",
      "status": "string",
      "rolePlayed": "string"
    }
  ]
}
```

### Notification DTOs

#### NotificationDTO
```json
{
  "id": "string",
  "notificationId": "string",
  "toUserId": "string",
  "type": "VOLUNTEER_SIGNED_UP|VOLUNTEER_CANCELLED|EVENT_UPDATED|EVENT_CANCELLED",
  "title": "string",
  "message": "string",
  "resource": {
    "eventId": "string",
    "participationId": "string"
  },
  "read": "boolean",
  "createdAt": "ISO-8601 datetime"
}
```

#### NotificationListResponse
```json
{
  "page": "number",
  "limit": "number",
  "total": "number",
  "items": [
    {
      "notificationId": "string",
      "type": "string",
      "title": "string",
      "message": "string",
      "resource": {
        "eventId": "string",
        "participationId": "string"
      },
      "read": "boolean",
      "createdAt": "ISO-8601 datetime"
    }
  ]
}
```

### Profile DTOs

#### VolunteerProfileDTO
```json
{
  "id": "string",
  "volunteerId": "string",
  "userId": "string",
  "bio": "string",
  "skills": ["string"],
  "interests": ["string"],
  "availability": {
    "days": ["string"],
    "timeWindows": [
      { "start": "HH:mm", "end": "HH:mm" }
    ],
    "timezone": "string"
  },
  "totalHours": "number",
  "eventsParticipated": "number",
  "createdAt": "ISO-8601 datetime",
  "updatedAt": "ISO-8601 datetime"
}
```

#### OrganizerProfileDTO
```json
{
  "id": "string",
  "organizerId": "string",
  "userId": "string",
  "organizationName": "string",
  "bio": "string",
  "website": "string",
  "address": {
    "line1": "string",
    "city": "string",
    "state": "string",
    "zip": "string",
    "country": "string"
  },
  "totalEvents": "number",
  "totalVolunteersManaged": "number",
  "isVerified": "boolean",
  "createdAt": "ISO-8601 datetime",
  "updatedAt": "ISO-8601 datetime"
}
```

---

## File Locations

### User Service DTOs
- `user-service/src/main/java/com/example/user_service/dto/`
  - `RegisterRequest.java`
  - `LoginRequest.java`
  - `AuthResponse.java`
  - `RefreshTokenRequest.java`
  - `RefreshTokenResponse.java`
  - `UpdateProfileRequest.java`
  - `ProfileResponse.java`
  - `OrganizerSummaryResponse.java`
  - `UserDTO.java`
  - `VolunteerProfileDTO.java`
  - `OrganizerProfileDTO.java`
  - `OrganizerSummaryDTO.java`

### Event Service DTOs
- `event-service/src/main/java/com/example/eventservice/dto/`
  - `CreateEventRequest.java`
  - `UpdateEventRequest.java`
  - `CancelEventRequest.java`
  - `EventDTO.java`
  - `EventDetailsResponse.java`
  - `EventListResponse.java`
  - `EventVolunteersResponse.java`
  - `SignupEventRequest.java`
  - `CancelParticipationRequest.java`
  - `UpdateParticipationRequest.java`
  - `ParticipationDTO.java`
  - `ParticipationHistoryResponse.java`
  - `NotificationDTO.java`
  - `NotificationListResponse.java`
  - `MarkNotificationReadRequest.java`

