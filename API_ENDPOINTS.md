# API Endpoints Documentation

## Base URLs
- **User Service:** `http://localhost:8081`
- **Event Service:** `http://localhost:8082`
- **API Gateway:** `http://localhost:8080`

---

## 1. Authentication Module (User Service)

### 1.1 Register User
**Endpoint:** `POST /api/v1/auth/register`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ❌ Not Required  
**Status Code:** `201 Created`

**Request Body:**
```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "phone": "9876543210",
  "password": "Password@123",
  "role": "VOLUNTEER",
  "volunteerProfile": {
    "bio": "I love volunteering",
    "skills": ["Teaching", "Coding"],
    "interests": ["Education", "Tech"]
  }
}
```

**Response Body:**
```json
{
  "user": {
    "id": "user_123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "phone": "9876543210",
    "role": "VOLUNTEER",
    "status": "ACTIVE",
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:00:00",
    "lastLogin": null
  },
  "tokens": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "expiresIn": 900
  }
}
```

---

### 1.2 Login User
**Endpoint:** `POST /api/v1/auth/login`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ❌ Not Required  
**Status Code:** `200 OK`

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "Password@123"
}
```

**Response Body:**
```json
{
  "user": {
    "id": "user_123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "phone": "9876543210",
    "role": "VOLUNTEER",
    "status": "ACTIVE",
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:00:00",
    "lastLogin": "2026-03-05T10:30:00"
  },
  "tokens": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "expiresIn": 900
  }
}
```

---

### 1.3 Refresh Token
**Endpoint:** `POST /api/v1/auth/refresh`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ❌ Not Required  
**Status Code:** `200 OK`

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "expiresIn": 900
}
```

---

### 1.4 Logout User
**Endpoint:** `POST /api/v1/auth/logout`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `204 No Content`

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Response Body:** Empty

---

## 2. Profile Module (User Service)

### 2.1 Get Current User Profile
**Endpoint:** `GET /api/v1/me`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Query Parameters:** None

**Response Body:**
```json
{
  "user": {
    "id": "user_123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "phone": "9876543210",
    "role": "VOLUNTEER",
    "status": "ACTIVE",
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:00:00",
    "lastLogin": "2026-03-05T10:30:00"
  },
  "profile": {
    "id": "profile_123",
    "bio": "I love volunteering",
    "skills": ["Teaching", "Coding"],
    "interests": ["Education", "Tech"],
    "totalHours": 45,
    "eventsParticipated": 3,
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:00:00"
  }
}
```

---

### 2.2 Update Current User Profile
**Endpoint:** `PATCH /api/v1/me`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe Updated",
  "phone": "9876543211",
  "bio": "Updated bio",
  "skills": ["Teaching", "Coding", "Leadership"],
  "interests": ["Education", "Tech", "Social Work"]
}
```

**Response Body:**
```json
{
  "user": {
    "id": "user_123",
    "email": "john@example.com",
    "fullName": "John Doe Updated",
    "phone": "9876543211",
    "role": "VOLUNTEER",
    "status": "ACTIVE",
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:45:00",
    "lastLogin": "2026-03-05T10:30:00"
  },
  "profile": {
    "id": "profile_123",
    "bio": "Updated bio",
    "skills": ["Teaching", "Coding", "Leadership"],
    "interests": ["Education", "Tech", "Social Work"],
    "totalHours": 45,
    "eventsParticipated": 3,
    "createdAt": "2026-03-05T10:00:00",
    "updatedAt": "2026-03-05T10:45:00"
  }
}
```

---

### 2.3 Get Organizer Summary
**Endpoint:** `GET /api/v1/organizers/me/summary`  
**Base URL:** `http://localhost:8081`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Response Body:**
```json
{
  "organizerId": "profile_456",
  "organization": "Tech for Good Foundation",
  "totalEvents": 12,
  "totalVolunteersManaged": 85,
  "totalVolunteerHours": 340,
  "eventsThisMonth": 3,
  "volunteerRetentionRate": 78.5,
  "isVerified": true,
  "recentSignups": [
    {
      "volunteerId": "volunteer_1",
      "name": "Alice Johnson",
      "signupDate": "2026-03-05T10:00:00",
      "eventTitle": "Education Drive"
    }
  ]
}
```

---

## 3. Event Module (Event Service)

### 3.1 Create Event
**Endpoint:** `POST /api/v1/events`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - ORGANIZER role)  
**Status Code:** `201 Created`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Community Cleanup Drive",
  "description": "Help us clean the local park",
  "location": "Central Park, Downtown",
  "city": "New York",
  "latitude": 40.7829,
  "longitude": -73.9654,
  "eventDate": "2026-03-15T09:00:00",
  "eventEndDate": "2026-03-15T14:00:00",
  "maxParticipants": 50,
  "imageUrl": "https://example.com/event.jpg",
  "tags": ["cleanup", "environment", "community"]
}
```

**Response Body:**
```json
{
  "id": "event_001",
  "organizerId": "org_123",
  "title": "Community Cleanup Drive",
  "description": "Help us clean the local park",
  "location": "Central Park, Downtown",
  "city": "New York",
  "latitude": 40.7829,
  "longitude": -73.9654,
  "eventDate": "2026-03-15T09:00:00",
  "eventEndDate": "2026-03-15T14:00:00",
  "maxParticipants": 50,
  "currentParticipants": 0,
  "status": "OPEN",
  "imageUrl": "https://example.com/event.jpg",
  "tags": ["cleanup", "environment", "community"],
  "isFeatured": false,
  "createdAt": "2026-03-05T10:00:00",
  "updatedAt": "2026-03-05T10:00:00"
}
```

---

### 3.2 List Events
**Endpoint:** `GET /api/v1/events`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ❌ Not Required  
**Status Code:** `200 OK`

**Query Parameters:**
- `city` - Filter by city (optional)
- `q` - Search term for title/description (optional)
- `from` - Start date (ISO format, optional)
- `to` - End date (ISO format, optional)
- `availableOnly` - Show only OPEN events (default: false, optional)
- `page` - Page number (default: 0, optional)
- `limit` - Items per page (default: 10, optional)

**Example Request:**
```
GET http://localhost:8082/api/v1/events?city=New York&availableOnly=true&page=0&limit=10
```

**Response Body:**
```json
{
  "content": [
    {
      "id": "event_001",
      "organizerId": "org_123",
      "title": "Community Cleanup Drive",
      "description": "Help us clean the local park",
      "location": "Central Park, Downtown",
      "city": "New York",
      "latitude": 40.7829,
      "longitude": -73.9654,
      "eventDate": "2026-03-15T09:00:00",
      "eventEndDate": "2026-03-15T14:00:00",
      "maxParticipants": 50,
      "currentParticipants": 12,
      "status": "OPEN",
      "imageUrl": "https://example.com/event.jpg",
      "isFeatured": false,
      "createdAt": "2026-03-05T10:00:00",
      "updatedAt": "2026-03-05T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalPages": 1,
    "totalElements": 1
  }
}
```

---

### 3.3 Get Event Details
**Endpoint:** `GET /api/v1/events/{eventId}`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ❌ Not Required  
**Status Code:** `200 OK`

**Path Parameters:**
- `eventId` - The ID of the event

**Example Request:**
```
GET http://localhost:8082/api/v1/events/event_001
```

**Response Body:**
```json
{
  "id": "event_001",
  "organizerId": "org_123",
  "title": "Community Cleanup Drive",
  "description": "Help us clean the local park",
  "location": "Central Park, Downtown",
  "city": "New York",
  "latitude": 40.7829,
  "longitude": -73.9654,
  "eventDate": "2026-03-15T09:00:00",
  "eventEndDate": "2026-03-15T14:00:00",
  "maxParticipants": 50,
  "currentParticipants": 12,
  "status": "OPEN",
  "imageUrl": "https://example.com/event.jpg",
  "isFeatured": false,
  "tags": ["cleanup", "environment", "community"],
  "createdAt": "2026-03-05T10:00:00",
  "updatedAt": "2026-03-05T10:00:00"
}
```

---

### 3.4 Update Event
**Endpoint:** `PATCH /api/v1/events/{eventId}`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - Event Organizer)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `eventId` - The ID of the event

**Request Body:**
```json
{
  "title": "Community Cleanup Drive - Updated",
  "description": "Help us clean the local park - Bring your own tools",
  "requiredVolunteers": 60
}
```

**Response Body:** Same as Create Event response

---

### 3.5 Cancel Event
**Endpoint:** `POST /api/v1/events/{eventId}/cancel`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - Event Organizer)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `eventId` - The ID of the event

**Request Body:**
```json
{
  "cancellationReason": "Bad weather forecast"
}
```

**Response Body:**
```json
{
  "id": "event_001",
  "organizerId": "org_123",
  "title": "Community Cleanup Drive",
  "description": "Help us clean the local park",
  "location": "Central Park, Downtown",
  "status": "CANCELLED",
  "cancellationReason": "Bad weather forecast",
  ...
}
```

---

### 3.6 Get Event Volunteers
**Endpoint:** `GET /api/v1/events/{eventId}/volunteers`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - Event Organizer)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Query Parameters:**
- `page` - Page number (default: 0, optional)
- `limit` - Items per page (default: 10, optional)

**Example Request:**
```
GET http://localhost:8082/api/v1/events/event_001/volunteers?page=0&limit=10
```

**Response Body:**
```json
{
  "content": [
    {
      "id": "participation_1",
      "eventId": "event_001",
      "volunteerId": "volunteer_123",
      "volunteerName": "Alice Johnson",
      "status": "REGISTERED",
      "rolePlayed": "Team Lead",
      "hoursContributed": 5,
      "isAttended": true,
      "registeredAt": "2026-03-10T10:00:00",
      "attendedAt": "2026-03-15T09:00:00",
      "updatedAt": "2026-03-15T14:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalPages": 1,
    "totalElements": 1
  }
}
```

---

## 4. Participation Module (Event Service)

### 4.1 Signup for Event
**Endpoint:** `POST /api/v1/events/{eventId}/signup`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - VOLUNTEER role)  
**Status Code:** `201 Created`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `eventId` - The ID of the event

**Request Body:**
```json
{
  "rolePreference": "Team Lead",
  "notes": "I have experience in cleanup events"
}
```

**Response Body:**
```json
{
  "id": "participation_1",
  "eventId": "event_001",
  "volunteerId": "volunteer_123",
  "volunteerName": "Alice Johnson",
  "status": "REGISTERED",
  "rolePlayed": "Team Lead",
  "hoursContributed": 0,
  "isAttended": false,
  "registeredAt": "2026-03-10T10:00:00",
  "updatedAt": "2026-03-10T10:00:00",
  "attendedAt": null
}
```

---

### 4.2 Cancel Participation
**Endpoint:** `POST /api/v1/participations/{participationId}/cancel`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `participationId` - The ID of the participation record

**Request Body:**
```json
{
  "reason": "Personal emergency"
}
```

**Response Body:**
```json
{
  "id": "participation_1",
  "eventId": "event_001",
  "volunteerId": "volunteer_123",
  "volunteerName": "Alice Johnson",
  "status": "CANCELLED",
  "cancellationReason": "Personal emergency",
  "registeredAt": "2026-03-10T10:00:00",
  "updatedAt": "2026-03-12T10:00:00"
}
```

---

### 4.3 Get Participation History
**Endpoint:** `GET /api/v1/volunteers/me/participations`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token - VOLUNTEER role)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Query Parameters:**
- `status` - Filter by status (REGISTERED, ATTENDED, CANCELLED, optional)
- `from` - Start date (ISO format, optional)
- `to` - End date (ISO format, optional)
- `page` - Page number (default: 0, optional)
- `limit` - Items per page (default: 10, optional)

**Example Request:**
```
GET http://localhost:8082/api/v1/volunteers/me/participations?status=ATTENDED&page=0&limit=10
```

**Response Body:**
```json
{
  "content": [
    {
      "id": "participation_1",
      "eventId": "event_001",
      "eventTitle": "Community Cleanup Drive",
      "status": "ATTENDED",
      "rolePlayed": "Team Lead",
      "hoursContributed": 5,
      "isAttended": true,
      "registeredAt": "2026-03-10T10:00:00",
      "attendedAt": "2026-03-15T09:00:00",
      "updatedAt": "2026-03-15T14:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalPages": 1,
    "totalElements": 1
  }
}
```

---

### 4.4 Update Participation
**Endpoint:** `PATCH /api/v1/participations/{participationId}`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `participationId` - The ID of the participation record

**Request Body:**
```json
{
  "status": "ATTENDED",
  "rolePlayed": "Team Lead",
  "hoursContributed": 5
}
```

**Response Body:**
```json
{
  "id": "participation_1",
  "eventId": "event_001",
  "volunteerId": "volunteer_123",
  "status": "ATTENDED",
  "rolePlayed": "Team Lead",
  "hoursContributed": 5,
  "isAttended": true,
  "registeredAt": "2026-03-10T10:00:00",
  "attendedAt": "2026-03-15T09:00:00",
  "updatedAt": "2026-03-15T14:00:00"
}
```

---

## 5. Notification Module (Event Service)

### 5.1 Get Notifications
**Endpoint:** `GET /api/v1/notifications`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Query Parameters:**
- `read` - Filter by read status (true/false, optional)
- `page` - Page number (default: 0, optional)
- `limit` - Items per page (default: 10, optional)

**Example Request:**
```
GET http://localhost:8082/api/v1/notifications?read=false&page=0&limit=10
```

**Response Body:**
```json
{
  "content": [
    {
      "id": "notification_001",
      "recipientId": "user_123",
      "senderId": "volunteer_456",
      "title": "New Volunteer Signup",
      "message": "A volunteer has signed up for your event: Community Cleanup Drive",
      "type": "SIGNUP_CONFIRMATION",
      "isRead": false,
      "actionUrl": "/events/event_001",
      "createdAt": "2026-03-10T10:00:00",
      "readAt": null
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalPages": 1,
    "totalElements": 1
  }
}
```

---

### 5.2 Mark Notification as Read
**Endpoint:** `PATCH /api/v1/notifications/{notificationId}`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Path Parameters:**
- `notificationId` - The ID of the notification

**Request Body:**
```json
{}
```

**Response Body:**
```json
{
  "id": "notification_001",
  "recipientId": "user_123",
  "senderId": "volunteer_456",
  "title": "New Volunteer Signup",
  "message": "A volunteer has signed up for your event: Community Cleanup Drive",
  "type": "SIGNUP_CONFIRMATION",
  "isRead": true,
  "actionUrl": "/events/event_001",
  "createdAt": "2026-03-10T10:00:00",
  "readAt": "2026-03-10T10:05:00"
}
```

---

### 5.3 Mark All Notifications as Read
**Endpoint:** `POST /api/v1/notifications/mark-all-read`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `204 No Content`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:** Empty

**Response Body:** Empty

---

### 5.4 Get Unread Notification Count
**Endpoint:** `GET /api/v1/notifications/unread-count`  
**Base URL:** `http://localhost:8082`  
**Authentication:** ✅ Required (Bearer Token)  
**Status Code:** `200 OK`

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Response Body:**
```json
5
```

---

## Authentication Header Format

For all protected endpoints, include the Authorization header:

```
Authorization: Bearer <your_access_token>
```

The access token is obtained from the `/api/v1/auth/login` or `/api/v1/auth/register` endpoints.

---

## Error Responses

All endpoints may return error responses with the following format:

```json
{
  "timestamp": "2026-03-05T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input provided",
  "path": "/api/v1/events"
}
```

Common Status Codes:
- `400` - Bad Request (validation error)
- `401` - Unauthorized (missing/invalid token)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found (resource doesn't exist)
- `409` - Conflict (duplicate entry, business logic violation)
- `500` - Internal Server Error

---

## Testing Flow

### Step 1: Register & Login
1. POST `/api/v1/auth/register` → Get tokens
2. POST `/api/v1/auth/login` → Get fresh tokens

### Step 2: Setup Profiles
1. GET `/api/v1/me` → View profile
2. PATCH `/api/v1/me` → Update profile

### Step 3: Create Events (Organizer Role)
1. POST `/api/v1/events` → Create event
2. GET `/api/v1/events` → List all events
3. GET `/api/v1/events/{eventId}` → View specific event
4. PATCH `/api/v1/events/{eventId}` → Update event

### Step 4: Manage Participation (Volunteer Role)
1. POST `/api/v1/events/{eventId}/signup` → Signup for event
2. GET `/api/v1/volunteers/me/participations` → View history
3. PATCH `/api/v1/participations/{participationId}` → Update participation
4. POST `/api/v1/participations/{participationId}/cancel` → Cancel participation

### Step 5: Check Notifications
1. GET `/api/v1/notifications` → View all notifications
2. GET `/api/v1/notifications/unread-count` → Check unread count
3. PATCH `/api/v1/notifications/{notificationId}` → Mark as read
4. POST `/api/v1/notifications/mark-all-read` → Mark all as read

### Step 6: View Organizer Dashboard
1. GET `/api/v1/organizers/me/summary` → See organizer stats
2. GET `/api/v1/events/{eventId}/volunteers` → See event participants
3. POST `/api/v1/events/{eventId}/cancel` → Cancel event if needed
