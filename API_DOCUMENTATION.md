# REST API Documentation - Volunteer Management Platform

## Overview

This document provides complete specifications for all REST API endpoints organized by module.

**Base URL:** `http://localhost:8081` (User Service) and `http://localhost:8082` (Event Service)

**API Version:** `/api/v1`

**Authentication:** JWT Bearer Token in Authorization header

---

## Table of Contents

1. [Authentication Module](#1-authentication-module)
2. [Profiles Module](#2-profiles-module)
3. [Events Module](#3-events-module)
4. [Participation Module](#4-participation-module)
5. [Notifications Module](#5-notifications-module)

---

## 1. Authentication Module

### 1.1 Register User

**Endpoint:** `POST /api/v1/auth/register`

**Description:** Register a new user (VOLUNTEER or ORGANIZER)

**Request:**
```json
{
  "role": "VOLUNTEER",
  "email": "vol@email.com",
  "phone": "+14690001111",
  "fullName": "Akhil Kumar",
  "password": "Str0ngP@ssword!",
  "profile": {
    "bio": "Happy to help weekends.",
    "skills": ["First Aid"],
    "interests": ["Environment"]
  }
}
```

**Response (201 Created):**
```json
{
  "user": {
    "id": "usr_456",
    "role": "VOLUNTEER",
    "email": "vol@email.com",
    "fullName": "Akhil Kumar",
    "status": "ACTIVE"
  },
  "tokens": {
    "accessToken": "eyJhbGciOi...",
    "refreshToken": "rfr_abc123..."
  }
}
```

---

### 1.2 Login User

**Endpoint:** `POST /api/v1/auth/login`

**Description:** Authenticate user and get tokens

**Request:**
```json
{
  "email": "vol@email.com",
  "password": "Str0ngP@ssword!"
}
```

**Response (200 OK):**
```json
{
  "user": {
    "id": "usr_456",
    "role": "VOLUNTEER",
    "email": "vol@email.com"
  },
  "tokens": {
    "accessToken": "eyJhbGciOi...",
    "refreshToken": "rfr_abc123..."
  }
}
```

---

### 1.3 Refresh Token

**Endpoint:** `POST /api/v1/auth/refresh`

**Description:** Get a new access token using refresh token

**Request:**
```json
{
  "refreshToken": "rfr_abc123..."
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOi..."
}
```

---

### 1.4 Logout

**Endpoint:** `POST /api/v1/auth/logout`

**Description:** Invalidate refresh token and logout

**Request:**
```json
{
  "refreshToken": "rfr_abc123..."
}
```

**Response (204 No Content)**

---

## 2. Profiles Module

### 2.1 Get My Profile

**Endpoint:** `GET /api/v1/me`

**Description:** Get current user's profile

**Headers:** `Authorization: Bearer <accessToken>`

**Response (200 OK) - Volunteer:**
```json
{
  "user": {
    "id": "usr_456",
    "role": "VOLUNTEER",
    "email": "vol@email.com"
  },
  "profile": {
    "volunteerId": "vol_201",
    "bio": "Happy to help weekends.",
    "skills": ["First Aid"],
    "interests": ["Environment"]
  }
}
```

**Response (200 OK) - Organizer:**
```json
{
  "user": {
    "id": "usr_123",
    "role": "ORGANIZER",
    "email": "john@email.com"
  },
  "profile": {
    "organizerId": "org_101",
    "organizationName": "Frisco Community Org",
    "bio": "We organize weekly clean-ups.",
    "website": "https://example.org"
  }
}
```

---

### 2.2 Update My Profile

**Endpoint:** `PATCH /api/v1/me`

**Description:** Update current user's profile

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "fullName": "Akhil Kumar",
  "phone": "+14690002222",
  "profile": {
    "bio": "Available Saturdays.",
    "skills": ["First Aid", "Event Setup"]
  }
}
```

**Response (200 OK):** Same as Get My Profile

---

### 2.3 Organizer Dashboard Summary

**Endpoint:** `GET /api/v1/organizers/me/summary`

**Description:** Get organizer's dashboard with event and volunteer stats

**Headers:** `Authorization: Bearer <accessToken>`

**Response (200 OK):**
```json
{
  "organizerId": "org_101",
  "activeEvents": 3,
  "totalVolunteersSignedUp": 87,
  "recentSignups": [
    {
      "eventId": "evt_301",
      "volunteerName": "Akhil Kumar",
      "signedUpAt": "2026-02-25T10:10:10Z"
    }
  ]
}
```

---

## 3. Events Module

### 3.1 Create Event

**Endpoint:** `POST /api/v1/events`

**Description:** Create a new event (ORGANIZER only)

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "title": "Park Clean-up",
  "description": "Bring gloves and water.",
  "location": {
    "name": "Frisco Central Park",
    "address": "123 Park Rd, Frisco, TX",
    "lat": 33.15,
    "lng": -96.823
  },
  "startTime": "2026-03-12T15:00:00Z",
  "endTime": "2026-03-12T18:00:00Z",
  "requiredVolunteers": 25,
  "tags": ["Environment", "Outdoor"]
}
```

**Response (201 Created):**
```json
{
  "eventId": "evt_301",
  "status": "PUBLISHED"
}
```

---

### 3.2 List Events

**Endpoint:** `GET /api/v1/events`

**Description:** List all published events with pagination and filters

**Query Parameters:**
- `from` (ISO datetime) - Filter events from this date
- `to` (ISO datetime) - Filter events until this date
- `city` (string) - Filter by city
- `tags` (comma-separated) - Filter by tags
- `q` (string) - Search in title/description
- `availableOnly` (boolean) - Show only events with available spots
- `page` (number, default: 1) - Page number
- `limit` (number, default: 10) - Items per page

**Response (200 OK):**
```json
{
  "page": 1,
  "limit": 10,
  "total": 42,
  "items": [
    {
      "eventId": "evt_301",
      "title": "Park Clean-up",
      "startTime": "2026-03-12T15:00:00Z",
      "requiredVolunteers": 25,
      "spotsFilled": 10,
      "status": "PUBLISHED",
      "tags": ["Environment"]
    }
  ]
}
```

---

### 3.3 Get Event Details

**Endpoint:** `GET /api/v1/events/{eventId}`

**Description:** Get detailed information about an event

**Response (200 OK):**
```json
{
  "event": {
    "eventId": "evt_301",
    "title": "Park Clean-up",
    "description": "Bring gloves and water.",
    "location": {
      "name": "Frisco Central Park",
      "address": "123 Park Rd, Frisco, TX",
      "lat": 33.15,
      "lng": -96.823
    },
    "startTime": "2026-03-12T15:00:00Z",
    "endTime": "2026-03-12T18:00:00Z",
    "requiredVolunteers": 25,
    "spotsFilled": 10,
    "status": "PUBLISHED",
    "tags": ["Environment", "Outdoor"],
    "createdAt": "2026-02-24T12:00:00Z"
  },
  "organizer": {
    "organizerId": "org_101",
    "organizationName": "Frisco Community Org"
  }
}
```

---

### 3.4 Update Event

**Endpoint:** `PATCH /api/v1/events/{eventId}`

**Description:** Update event details (ORGANIZER only)

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "title": "Park Clean-up (Updated)",
  "requiredVolunteers": 30,
  "status": "PUBLISHED"
}
```

**Response (200 OK):** Event object with updated fields

---

### 3.5 Cancel Event

**Endpoint:** `POST /api/v1/events/{eventId}/cancel`

**Description:** Cancel an event (ORGANIZER only)

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "reason": "Weather conditions"
}
```

**Response (200 OK):**
```json
{
  "eventId": "evt_301",
  "status": "CANCELLED"
}
```

---

### 3.6 Get Event Volunteers

**Endpoint:** `GET /api/v1/events/{eventId}/volunteers`

**Description:** Get list of volunteers signed up for event (ORGANIZER only)

**Headers:** `Authorization: Bearer <accessToken>`

**Response (200 OK):**
```json
{
  "eventId": "evt_301",
  "requiredVolunteers": 25,
  "spotsFilled": 10,
  "volunteers": [
    {
      "volunteerId": "vol_201",
      "fullName": "Akhil Kumar",
      "status": "CONFIRMED",
      "signedUpAt": "2026-02-25T10:10:10Z"
    }
  ]
}
```

---

## 4. Participation Module

### 4.1 Sign Up for Event

**Endpoint:** `POST /api/v1/events/{eventId}/signup`

**Description:** Volunteer signs up for an event

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "rolePreference": "Cleaner",
  "notes": "I can bring trash bags."
}
```

**Response (201 Created):**
```json
{
  "participationId": "par_401",
  "eventId": "evt_301",
  "status": "CONFIRMED"
}
```

**Validation Rules:**
- Cannot signup if event is full
- Cannot signup if event is cancelled
- Prevent duplicate signup for same event

---

### 4.2 Cancel Participation

**Endpoint:** `POST /api/v1/participations/{participationId}/cancel`

**Description:** Volunteer cancels participation

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "reason": "Schedule conflict"
}
```

**Response (200 OK):**
```json
{
  "participationId": "par_401",
  "status": "CANCELLED",
  "cancelledAt": "2026-02-26T09:00:00Z"
}
```

---

### 4.3 Get My Participations

**Endpoint:** `GET /api/v1/volunteers/me/participations`

**Description:** Get current volunteer's participation history

**Headers:** `Authorization: Bearer <accessToken>`

**Query Parameters:**
- `status` (comma-separated) - Filter by status (CONFIRMED, CANCELLED, ATTENDED)
- `from` (ISO datetime) - Filter from date
- `to` (ISO datetime) - Filter until date
- `page` (number, default: 1)
- `limit` (number, default: 10)

**Response (200 OK):**
```json
{
  "page": 1,
  "limit": 10,
  "total": 7,
  "items": [
    {
      "participationId": "par_401",
      "eventId": "evt_301",
      "eventTitle": "Park Clean-up",
      "date": "2026-03-12",
      "status": "ATTENDED",
      "rolePlayed": "Cleaner"
    }
  ]
}
```

---

### 4.4 Update Participation

**Endpoint:** `PATCH /api/v1/participations/{participationId}`

**Description:** Mark attendance or update role (ORGANIZER only)

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "status": "ATTENDED",
  "rolePlayed": "Team Lead"
}
```

**Response (200 OK):** Updated participation object

---

## 5. Notifications Module

### 5.1 List Notifications

**Endpoint:** `GET /api/v1/notifications`

**Description:** Get notifications for current user

**Headers:** `Authorization: Bearer <accessToken>`

**Query Parameters:**
- `read` (boolean) - Filter by read status
- `page` (number, default: 1)
- `limit` (number, default: 10)

**Response (200 OK):**
```json
{
  "page": 1,
  "limit": 10,
  "total": 5,
  "items": [
    {
      "notificationId": "ntf_501",
      "type": "VOLUNTEER_SIGNED_UP",
      "title": "New volunteer signed up",
      "message": "Akhil Kumar signed up for Park Clean-up.",
      "resource": {
        "eventId": "evt_301",
        "participationId": "par_401"
      },
      "read": false,
      "createdAt": "2026-02-25T10:10:12Z"
    }
  ]
}
```

---

### 5.2 Mark Notification Read

**Endpoint:** `PATCH /api/v1/notifications/{notificationId}`

**Description:** Mark notification as read/unread

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "read": true
}
```

**Response (200 OK)**

---

## Notification Types

- `VOLUNTEER_SIGNED_UP` - A volunteer signed up for your event
- `VOLUNTEER_CANCELLED` - A volunteer cancelled participation
- `EVENT_UPDATED` - An event you're registered for was updated
- `EVENT_CANCELLED` - An event you're registered for was cancelled

---

## Error Response Format

All error responses follow this format:

**Response (400/401/403/404/500):**
```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable error message",
    "details": []
  },
  "timestamp": "2026-02-25T10:10:12Z"
}
```

---

## Summary

**Total Endpoints:** 18

### By Service:
- **User Service (Port 8081):** 6 endpoints (Auth + Profiles)
- **Event Service (Port 8082):** 12 endpoints (Events + Participation + Notifications)

### By Method:
- **POST:** 7 endpoints
- **GET:** 8 endpoints
- **PATCH:** 3 endpoints

