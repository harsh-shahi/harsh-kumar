# 🤝 Web Platform for Volunteer Management and Outreach

A comprehensive **Spring Boot Microservices** application for managing volunteer events, registrations, and community outreach initiatives. Fully refactored to follow professional API standards with versioning, DTOs, pagination, and standardized error handling.

**🎉 V2.0 - REFACTORED WITH PRODUCTION-READY STANDARDS**
- ✅ Versioned APIs (`/api/v1`)
- ✅ Complete DTO layer (no entity exposure)
- ✅ Pagination support
- ✅ Standardized error responses
- ✅ Refresh token system
- ✅ Role-based profiles (Volunteer & Organizer)
- ✅ Advanced search and filtering
- ✅ Notification system
- ✅ Attendance tracking

---

## 📋 Table of Contents
- [Overview](#overview)
- [NEW - Refactoring Guide](#-new---refactoring-guide)
- [Architecture](#architecture)
- [Microservices](#microservices)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Running the Services](#running-the-services)
- [Database Configuration](#database-configuration)
- [API Endpoints (v1)](#-api-endpoints-v1)
- [Error Response Format](#-error-response-format)
- [Testing with Postman](#testing-with-postman)
- [Troubleshooting](#troubleshooting)

---

## Current Local API Guide

For the latest local endpoints, startup order, gateway routes, and test credentials, see:

[ENDPOINTS_AND_CREDENTIALS.md](ENDPOINTS_AND_CREDENTIALS.md)

Quick service map:

| Service | Port | URL |
|---|---:|---|
| Eureka Server | 8761 | `http://localhost:8761` |
| Config Server | 8888 | `http://localhost:8888` |
| API Gateway | 8080 | `http://localhost:8080` |
| User Service | 8081 | `http://localhost:8081` |
| Event Service | 8082 | `http://localhost:8082` |

There are no default application users. Register a volunteer or organizer first with `POST /api/v1/auth/register`, then login with `POST /api/v1/auth/login` and use `Authorization: Bearer <accessToken>` for protected endpoints.

Secrets are loaded through environment variables. Copy `.env.example` for reference, but never commit a real `.env` file. In PowerShell, set `DB_USERNAME`, `DB_PASSWORD`, `DB_URL`, and `JWT_SECRET` before starting the services.

---

## 🎯 Overview

A microservices-based platform that enables:
- ✅ **User Registration & Authentication** - JWT + Refresh Token
- ✅ **Volunteer & Organizer Profiles** - Separate profile models
- ✅ **Event Management** - Create, update, delete, search, cancel
- ✅ **Event Participation** - Signup, waitlist, attendance tracking
- ✅ **Notifications** - Type-based notifications with read status
- ✅ **API Gateway** - Single entry point for all services
- ✅ **Service Discovery** - Eureka-based service registration
- ✅ **Centralized Configuration** - Config Server for property management
- ✅ **Pagination** - All list endpoints support pagination
- ✅ **Advanced Search** - Filter by city, date range, tags, availability

---

## 🔄 NEW - REFACTORING GUIDE

**For complete refactoring documentation, see:**
- [REFACTORING_GUIDE.md](REFACTORING_GUIDE.md) - Detailed entity, DTO, repository structure
- [CONTROLLER_IMPLEMENTATION_GUIDE.md](CONTROLLER_IMPLEMENTATION_GUIDE.md) - Controller examples with /api/v1 versioning
- [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json) - Import in Postman for testing

**Key Changes:**
1. All endpoints prefixed with `/api/v1`
2. Request/Response use standardized DTOs
3. All list endpoints return paginated responses
4. Standard error response format (see below)
5. Separate user types with distinct profiles
6. Refresh token system for JWT renewal
7. Event status management (OPEN, CANCELLED, COMPLETED, etc.)
8. Participation status tracking (REGISTERED, ATTENDED, etc.)

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│         API Gateway (Port 8080)                     │
│    Centralized Entry Point for all Services         │
└────────────────┬────────────────────────────────────┘
                 │
    ┌────────────┼──────────┬──────────────┐
    │            │          │              │
┌───▼───┐  ┌────▼────┐  ┌──▼────────┐   │
│User   │  │ Event   │  │ Config    │   │
│Service│  │ Service │  │ Server    │   │
│(8081) │  │ (8082)  │  │ (8888)    │   │
└───┬───┘  └────┬────┘  └──────────┘   │
    │           │                       │
    └───────────┴───────────┬───────────┤
                            │           │
                    ┌───────▼──────┐   │
                    │  MySQL DB    │   │
                    │ volunteer_db │   │
                    └──────────────┘   │
                                       │
                            Eureka Server (8761)
                         Service Discovery & Registry
```

---

## 🔧 Microservices

| Service | Port | Purpose | Status |
|---------|------|---------|--------|
| **Eureka Server** | 8761 | Service Discovery & Registry | ✅ Running |
| **Config Server** | 8888 | Centralized Configuration | ✅ Running |
| **User Service** | 8081 | Auth + Profile Management | ✅ Running |
| **Event Service** | 8082 | Event Management + Participation | ✅ Running |
| **API Gateway** | 8080 | Request Routing & Load Balancing | ✅ Running |

---

## 📦 Prerequisites

- **Java 17+** - `java -version`
- **Maven 3.8+** - `mvn -version`
- **MySQL 8.0+** - `mysql --version`
- **Postman** - For API testing (optional)

### Verify Installation:
```bash
java -version
mvn --version
mysql --version
```

---

## 🚀 Setup & Installation

### 1️⃣ Clone/Download the Project
```bash
cd D:\Web-Platform-for-Volunteer-Management-and-Outreach_Feb_Batch-8_2026
```

### 2️⃣ Create MySQL Database
```sql
mysql -h localhost -u root -p
# Enter password: <your_mysql_password>

CREATE DATABASE volunteer_db;
EXIT;
```

### 3️⃣ Run Database Schema (NEW)
```bash
# Run the SQL script from REFACTORING_GUIDE.md
mysql -h localhost -u root -p volunteer_db < schema.sql
```

### 4️⃣ Build All Services
```bash
mvn clean install -DskipTests
```

---

## 🎮 Running the Services

**⚠️ IMPORTANT: Start services in this exact order in different terminals**

### Terminal 1: Start Eureka Server (Service Registry)
```bash
cd eureka-server
mvn spring-boot:run
```
✅ **Wait for**: "Started EurekaServerApplication"
🌐 **Access**: http://localhost:8761

### Terminal 2: Start Config Server (Configuration Manager)
```bash
cd config-server
mvn spring-boot:run
```
✅ **Wait for**: "Started ConfigServerApplication"

### Terminal 3: Start User Service (Authentication)
```bash
cd user-service
mvn spring-boot:run
```
✅ **Wait for**: "Started UserServiceApplication"

### Terminal 4: Start Event Service (Events & Participations)
```bash
cd event-service
mvn spring-boot:run
```
✅ **Wait for**: "Started EventServiceApplication"

### Terminal 5: Start API Gateway (Entry Point)
```bash
cd api-gateway
mvn spring-boot:run
```
✅ **Wait for**: "Netty started on port(s): 8080"

---

## 💾 Database Configuration

### Database Details
- **Database Name**: `volunteer_db`
- **Host**: `localhost`
- **Port**: `3306`
- **Username**: `root`
- **Password**: `<your_mysql_password>`

### Tables Created Automatically (Hibernate DDL)
- ✅ `users` - User accounts with roles and profiles
- ✅ `volunteer_profiles` - Volunteer-specific profile data
- ✅ `organizer_profiles` - Organizer-specific profile data
- ✅ `events` - Event details with status and capacity
- ✅ `participations` - Event registrations with status
- ✅ `notifications` - User notifications with read status
- ✅ `refresh_tokens` - JWT refresh tokens
- ✅ `event_tags` - Event categorization
- ✅ `volunteer_skills` - Volunteer skills collection
- ✅ `volunteer_interests` - Volunteer interests collection

### Verify Database
```sql
mysql -h localhost -u root -p
USE volunteer_db;
SHOW TABLES;
DESC users;
EXIT;
```

---

## 🔗 API ENDPOINTS (v1)

**Base URL**: `http://localhost:8080/api/v1`

### 🔐 AUTH MODULE

#### POST `/auth/register`
Register a new user (VOLUNTEER or ORGANIZER)

**Request:**
```json
{
  "role": "VOLUNTEER",
  "email": "john@example.com",
  "fullName": "John Doe",
  "phone": "+919999999999",
  "password": "SecurePass@123",
  "profile": {
    "bio": "I love volunteering",
    "skills": ["Teaching", "Healthcare"],
    "interests": ["Education", "Community"]
  }
}
```

**Response (201):**
```json
{
  "user": {
    "id": "usr_123abc",
    "role": "VOLUNTEER",
    "email": "john@example.com",
    "fullName": "John Doe",
    "status": "ACTIVE"
  },
  "tokens": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 3600,
    "tokenType": "Bearer"
  }
}
```

#### POST `/auth/login`
Authenticate user and get JWT tokens

**Request:**
```json
{
  "email": "john@example.com",
  "password": "SecurePass@123"
}
```

**Response (200):**
```json
{
  "user": { ... },
  "tokens": { ... }
}
```

#### POST `/auth/refresh`
Refresh JWT access token

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

**Response (200):**
```json
{
  "accessToken": "new_token_here",
  "refreshToken": "new_refresh_token_here",
  "expiresIn": 3600,
  "tokenType": "Bearer"
}
```

#### POST `/auth/logout`
Revoke refresh token

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

**Response (204):** No Content

---

### 👤 PROFILE MODULE

#### GET `/me`
Get current user's full profile

**Headers**: `Authorization: Bearer {token}`

**Response (200):**
```json
{
  "user": {
    "id": "usr_123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "VOLUNTEER",
    "status": "ACTIVE"
  },
  "profile": {
    "id": "vol_456",
    "bio": "I love volunteering",
    "skills": ["Teaching", "Healthcare"],
    "interests": ["Education"],
    "totalHours": 12,
    "eventsParticipated": 3
  }
}
```

#### PATCH `/me`
Update current user's profile

**Headers**: `Authorization: Bearer {token}`

**Request:**
```json
{
  "fullName": "John Updated",
  "phone": "+919999999999",
  "bio": "Updated bio",
  "skills": ["Teaching", "Mentoring"],
  "interests": ["Education", "Healthcare"]
}
```

**Response (200):** Updated profile

#### GET `/organizers/me/summary`
Get organizer dashboard summary (ORGANIZER only)

**Headers**: `Authorization: Bearer {token}`

**Response (200):**
```json
{
  "activeEvents": 5,
  "totalVolunteersSignedUp": 127,
  "recentSignups": [
    {
      "volunteerId": "vol_1",
      "volunteerName": "Jane Doe",
      "eventId": "evt_1",
      "eventTitle": "Park Cleanup",
      "signupDate": "2026-03-01T10:30:00",
      "status": "REGISTERED"
    }
  ]
}
```

---

### 📅 EVENTS MODULE

#### POST `/events`
Create a new event (ORGANIZER only)

**Headers**: `Authorization: Bearer {token}`

**Request:**
```json
{
  "title": "Community Cleanup Drive",
  "description": "Help clean up the local park",
  "location": "Central Park, New York",
  "city": "NewYork",
  "latitude": 40.7829,
  "longitude": -73.9654,
  "eventDate": "2026-04-15T10:00:00",
  "eventEndDate": "2026-04-15T14:00:00",
  "maxParticipants": 50,
  "tags": ["Cleanup", "Environment"],
  "imageUrl": "https://example.com/image.jpg"
}
```

**Response (201):** Event object

#### GET `/events`
Get events with advanced search and pagination

**Query Parameters:**
- `page=1` - Page number (default: 1)
- `limit=10` - Items per page (default: 10)
- `city=NewYork` - Filter by city
- `search=cleanup` - Search in title
- `from=2026-03-01T00:00:00` - Date range start
- `to=2026-12-31T23:59:59` - Date range end
- `availableOnly=true` - Only events with available spots

**Response (200):**
```json
{
  "page": 1,
  "limit": 10,
  "total": 25,
  "totalPages": 3,
  "items": [
    {
      "id": "evt_123",
      "organizerId": "usr_456",
      "title": "Community Cleanup",
      "location": "Central Park",
      "city": "NewYork",
      "eventDate": "2026-04-15T10:00:00",
      "maxParticipants": 50,
      "currentParticipants": 35,
      "status": "OPEN"
    }
  ],
  "hasNext": true,
  "hasPrevious": false
}
```

#### GET `/events/{eventId}`
Get single event details

**Response (200):** Event object with organizer info

#### PATCH `/events/{eventId}`
Update event (ORGANIZER only)

**Request:** Event fields to update

**Response (200):** Updated event

#### POST `/events/{eventId}/cancel`
Cancel an event (ORGANIZER only)

**Request:**
```json
{
  "cancellationReason": "Weather conditions"
}
```

**Response (200):** Updated event with CANCELLED status

---

### 🤝 PARTICIPATION MODULE

#### POST `/events/{eventId}/signup`
Register for an event (VOLUNTEER only)

**Headers**: `Authorization: Bearer {token}`

**Request:**
```json
{
  "allowWaitlist": true
}
```

**Response (201):** Participation object

#### POST `/participations/{participationId}/cancel`
Cancel event participation (VOLUNTEER only)

**Request:**
```json
{
  "cancelReason": "Personal emergency"
}
```

**Response (200):** Cancelled participation

#### GET `/volunteers/me/participations`
Get current volunteer's participations

**Query Parameters:**
- `page=1` - Page number
- `limit=10` - Items per page
- `status=REGISTERED` - Filter by status (REGISTERED, ATTENDED, CANCELLED, etc.)
- `from=2026-03-01T00:00:00` - Date range
- `to=2026-12-31T23:59:59` - Date range

**Response (200):** Paginated participation list

#### PATCH `/participations/{participationId}`
Mark participation attendance (ORGANIZER only)

**Request:**
```json
{
  "status": "ATTENDED",
  "rolePlayed": "Team Lead",
  "hoursContributed": 4
}
```

**Response (200):** Updated participation with attendance

---

### 🔔 NOTIFICATIONS MODULE

#### GET `/notifications`
Get current user's notifications

**Query Parameters:**
- `page=1` - Page number
- `limit=10` - Items per page
- `unreadOnly=true` - Filter unread notifications only

**Response (200):** Paginated notification list

#### PATCH `/notifications/{notificationId}`
Mark notification as read

**Response (200):** Updated notification

---

## ❗ ERROR RESPONSE FORMAT

All errors follow this standardized format:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      {
        "field": "email",
        "issue": "Email is already in use"
      },
      {
        "field": "password",
        "issue": "Password does not meet strength requirements"
      }
    ]
  },
  "timestamp": "2026-03-02T10:30:45"
}
```

### HTTP Status Codes & Error Codes:

| HTTP Status | Error Code | Scenario |
|-------------|-----------|----------|
| 400 | VALIDATION_ERROR | Input validation failed |
| 401 | UNAUTHORIZED | Authentication failed (invalid credentials) |
| 403 | FORBIDDEN | Authorization failed (insufficient permissions) |
| 404 | NOT_FOUND | Resource not found |
| 409 | CONFLICT | Duplicate signup, event full, event cancelled |
| 422 | VALIDATION_ERROR | Invalid request body |
| 500 | INTERNAL_SERVER_ERROR | Server error |

---

## 🧪 Testing with Postman

### Step 1: Import Postman Collection
1. Download [POSTMAN_COLLECTION.json](POSTMAN_COLLECTION.json)
2. Open Postman → Import → Select the file
3. Postman will create a collection with all endpoints

### Step 2: Set Environment Variables
Create environment in Postman with:
- `base_url`: http://localhost:8080
- `access_token`: (auto-filled after login)
- `refresh_token`: (auto-filled after login)
- `event_id`: (from create event response)
- `participation_id`: (from signup response)

### Step 3: Run Requests in Order
1. **Register User** → Get user ID
2. **Login** → Get tokens
3. **Create Event** → Get event ID
4. **Signup for Event** → Get participation ID
5. **Get Notifications** → Verify notifications
6. **Mark Attendance** → Complete participation

---

## 🐛 Troubleshooting

### ❌ Error: "Connection refused" for MySQL
**Solution:**
```bash
# Check if MySQL is running
mysql -h localhost -u root -p
# Enter password: <your_mysql_password>

# If connection fails, start MySQL service on Windows:
net start MySQL80
```

### ❌ Error: "Unknown database 'volunteer_db'"
**Solution:**
```sql
mysql -h localhost -u root -p
CREATE DATABASE volunteer_db;
EXIT;
```

### ❌ Error: "No spring.config.import property has been defined"
**Solution:** Config Server must be running. Start it in Terminal 2 before User/Event services.

### ❌ Error: "Failed to register with Eureka"
**Solution:** Eureka Server must be running first. Start it in Terminal 1.

### ❌ Port Already in Use
```bash
# Find process using port
netstat -ano | findstr :8081
# Kill process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### ❌ "Access denied for user 'root'"
**Solution:** Password is wrong. Verify your local MySQL password or DB_PASSWORD environment variable

### ❌ JWT Token Validation Error
**Solution:**
1. Ensure token hasn't expired (1 hour default)
2. Use `/api/v1/auth/refresh` to get new token
3. Check token starts with "Bearer " in Authorization header

---

## 📊 Service Status Dashboard

**Check Eureka Dashboard:**
```
http://localhost:8761
```

You should see:
- ✅ eureka-server (Itself)
- ✅ USER-SERVICE (Port 8081) - Status: UP
- ✅ EVENT-SERVICE (Port 8082) - Status: UP
- ✅ CONFIG-SERVER (Port 8888) - Status: UP
- ✅ API-GATEWAY (Port 8080) - Status: UP

---

## 🏗️ Project Structure

```
Web-Platform-for-Volunteer-Management-and-Outreach/
├── user-service/
│   ├── src/main/java/.../controller/     [AuthController, ProfileController]
│   ├── src/main/java/.../service/        [AuthService, ProfileService]
│   ├── src/main/java/.../repository/     [UserRepository, RefreshTokenRepository]
│   ├── src/main/java/.../entity/         [User, VolunteerProfile, OrganizerProfile]
│   ├── src/main/java/.../dto/            [RegisterRequest, AuthResponse, UserDTO]
│   ├── src/main/java/.../security/       [SecurityConfig, JwtFilter]
│   └── pom.xml
├── event-service/
│   ├── src/main/java/.../controller/     [EventController, ParticipationController]
│   ├── src/main/java/.../service/        [EventService, ParticipationService]
│   ├── src/main/java/.../repository/     [EventRepository, ParticipationRepository]
│   ├── src/main/java/.../entity/         [Event, Participation, Notification]
│   ├── src/main/java/.../dto/            [EventDTO, ParticipationDTO, PaginatedResponse]
│   ├── src/main/java/.../exception/      [GlobalExceptionHandler]
│   └── pom.xml
├── api-gateway/
├── eureka-server/
├── config-server/
├── REFACTORING_GUIDE.md
├── CONTROLLER_IMPLEMENTATION_GUIDE.md
├── POSTMAN_COLLECTION.json
└── README.md
```

---

## 📝 Notes

- **JWT Tokens** expire after 1 hour. Use refresh endpoint to get new token.
- **Refresh Tokens** expire after 7 days and are stored securely in database.
- **Hibernate DDL** is set to `update` mode - tables are created automatically.
- **UUIDs** are used as primary keys for better microservices compatibility.
- **All dates** use ISO 8601 format: `YYYY-MM-DDTHH:MM:SS`
- **Pagination** is 1-indexed (page 1 = first page)
- **Passwords** must contain: uppercase, lowercase, number, special character

---

## 📚 Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17+ | Backend Language |
| Spring Boot | 3.3.5 | Framework |
| Spring Cloud | 2023.0.3 | Microservices |
| Spring Data JPA | 3.3.5 | Database Access |
| Spring Security | 6.x | Authentication/Authorization |
| JWT (JJWT) | 0.11.5 | Token Generation & Validation |
| MySQL | 8.0+ | Database |
| Maven | 3.8+ | Build Tool |
| Lombok | 1.18+ | Code Generation |
| Validation | Jakarta | Request Validation |

---

## 🤝 Support

For issues or questions:
1. Check the **Troubleshooting** section above
2. Review [REFACTORING_GUIDE.md](REFACTORING_GUIDE.md)
3. Check [CONTROLLER_IMPLEMENTATION_GUIDE.md](CONTROLLER_IMPLEMENTATION_GUIDE.md)
4. Verify all services are running using Eureka Dashboard
5. Check MySQL database connection
6. Review service logs in terminal windows

---

## ✅ Final Checklist

Before deploying:
- [ ] MySQL database `volunteer_db` created
- [ ] All 5 services started in correct order
- [ ] Eureka Dashboard shows all services as UP
- [ ] Can register user via Postman
- [ ] Can login and get JWT token
- [ ] Can refresh token
- [ ] Can create event (as ORGANIZER)
- [ ] Can signup for event (as VOLUNTEER)
- [ ] Can view notifications
- [ ] Can mark attendance (as ORGANIZER)
- [ ] Data appears in MySQL database
- [ ] All error responses follow standard format
- [ ] Pagination working on list endpoints

---

## 🎓 Architecture Principles Applied

✅ **REST API Standards** - Proper HTTP methods, status codes, and conventions
✅ **API Versioning** - All endpoints prefixed with `/api/v1`
✅ **DTO Pattern** - Separate DTOs from entities
✅ **Pagination** - Efficient data handling
✅ **Error Standardization** - Consistent error response format
✅ **Security** - JWT + Refresh tokens, password hashing
✅ **Role-Based Access** - VOLUNTEER vs ORGANIZER
✅ **Separation of Concerns** - Controller, Service, Repository layers
✅ **Database Normalization** - Proper table structure and relationships
✅ **Scalability** - Microservices architecture with service discovery

---

**Happy volunteering! 🌟**

Latest Update: March 2, 2026 (Refactoring Complete)


---

## 🔧 Microservices

| Service | Port | Purpose | Status |
|---------|------|---------|--------|
| **Eureka Server** | 8761 | Service Discovery & Registry | ✅ Running |
| **Config Server** | 8888 | Centralized Configuration | ✅ Running |
| **User Service** | 8081 | Authentication & User Management | ✅ Running |
| **Event Service** | 8082 | Event & Participation Management | ✅ Running |
| **API Gateway** | 8080 | Request Routing & Load Balancing | ✅ Running |

---

## 📦 Prerequisites

- **Java 17+** - `java -version`
- **Maven 3.8+** - `mvn -version`
- **MySQL 8.0+** - `mysql --version`
- **Postman** - For API testing (optional, any HTTP client works)

### Verify Installation:
```bash
java -version
mvn --version
mysql --version
```

---

## 🚀 Setup & Installation

### 1️⃣ Clone/Download the Project
```bash
cd D:\Web-Platform-for-Volunteer-Management-and-Outreach_Feb_Batch-8_2026
```

### 2️⃣ Create MySQL Database
```sql
mysql -h localhost -u root -p
# Enter password: <your_mysql_password>

CREATE DATABASE volunteer_db;
EXIT;
```

Verify database was created:
```sql
mysql -h localhost -u root -p
SHOW DATABASES;
# Should show: volunteer_db
EXIT;
```

### 3️⃣ Build All Services
```bash
# From project root directory
mvn clean install -DskipTests
```

This builds all 5 microservices and resolves dependencies.

---

## 🎮 Running the Services

**⚠️ IMPORTANT: Start services in this exact order in different terminals**

### Terminal 1: Start Eureka Server (Service Registry)
```bash
cd eureka-server
mvn spring-boot:run
```
✅ **Wait for**: "Started EurekaServerApplication" (takes ~10 seconds)
🌐 **Access**: http://localhost:8761

### Terminal 2: Start Config Server (Configuration Manager)
```bash
cd config-server
mvn spring-boot:run
```
✅ **Wait for**: "Started ConfigServerApplication" (takes ~5 seconds)

### Terminal 3: Start User Service (Authentication)
```bash
cd user-service
mvn spring-boot:run
```
✅ **Wait for**: "Started UserServiceApplication"

### Terminal 4: Start Event Service (Events & Participations)
```bash
cd event-service
mvn spring-boot:run
```
✅ **Wait for**: "Started EventServiceApplication"

### Terminal 5: Start API Gateway (Entry Point)
```bash
cd api-gateway
mvn spring-boot:run
```
✅ **Wait for**: "Netty started on port 8080"

---

## 💾 Database Configuration

### Database Details
- **Database Name**: `volunteer_db`
- **Host**: `localhost`
- **Port**: `3306`
- **Username**: `root`
- **Password**: `<your_mysql_password>`

### Tables Created Automatically
When services start, Hibernate automatically creates:
- ✅ `users` - User accounts and credentials
- ✅ `events` - Volunteer events
- ✅ `participations` - Event registrations
- ✅ `notifications` - Event alerts

### Verify Database
```sql
mysql -h localhost -u root -p
USE volunteer_db;
SHOW TABLES;
DESC users;
DESC events;
EXIT;
```

---

## 🔗 API Endpoints

### User Service (Port 8081)

#### 1. Register User
```
POST http://localhost:8081/api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePassword@123",
  "role": "ROLE_VOLUNTEER"
}

Response: "User Registered Successfully"
```

#### 2. Login User (Get JWT Token)
```
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "SecurePassword@123"
}

Response: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

#### 3. Health Check
```
GET http://localhost:8081/actuator/health

Response: {"status":"UP"}
```

---

### Event Service (Port 8082)

#### 1. Create Event
```
POST http://localhost:8082/api/events
Content-Type: application/json

{
  "title": "Community Cleanup Drive",
  "description": "Help clean up the local park",
  "location": "Central Park, New York",
  "eventDate": "2026-03-15",
  "maxParticipants": 50
}

Response: {
  "id": 1,
  "title": "Community Cleanup Drive",
  ... other fields
}
```

#### 2. Get All Events
```
GET http://localhost:8082/api/events

Response: [
  {
    "id": 1,
    "title": "Community Cleanup Drive",
    ...
  }
]
```

#### 3. Get Event by ID
```
GET http://localhost:8082/api/events/1

Response: {
  "id": 1,
  "title": "Community Cleanup Drive",
  ...
}
```

#### 4. Update Event
```
PUT http://localhost:8082/api/events/1
Content-Type: application/json

{
  "title": "Updated Event Title",
  "maxParticipants": 75
  ... other fields
}

Response: Updated event object
```

#### 5. Delete Event
```
DELETE http://localhost:8082/api/events/1

Response: 204 No Content
```

#### 6. Register for Event (Participation)
```
POST http://localhost:8082/api/participations
Content-Type: application/json

{
  "userId": 1,
  "eventId": 1
}

Response: Success message
```

#### 7. Health Check
```
GET http://localhost:8082/actuator/health

Response: {"status":"UP"}
```

---

## 🧪 Testing with Postman

### Step 1: Download Postman
- Visit: https://www.postman.com/downloads/

### Step 2: Import Requests
Create a new **Collection** called "Volunteer Platform"

### Step 3: Add Requests

**Request 1: Register User**
- Method: `POST`
- URL: `http://localhost:8081/api/auth/register`
- Body (JSON):
```json
{
  "username": "volunteer1",
  "email": "volunteer@test.com",
  "password": "Test@123456",
  "role": "ROLE_VOLUNTEER"
}
```

**Request 2: Login User**
- Method: `POST`
- URL: `http://localhost:8081/api/auth/login`
- Body (JSON):
```json
{
  "username": "volunteer1",
  "password": "Test@123456"
}
```
→ **Copy the JWT token from response**

**Request 3: Create Event**
- Method: `POST`
- URL: `http://localhost:8082/api/events`
- Headers: `Authorization: Bearer <PASTE_JWT_TOKEN>`
- Body (JSON):
```json
{
  "title": "Beach Cleanup",
  "description": "Clean up the beach and surrounding areas",
  "location": "Santa Monica Beach",
  "eventDate": "2026-04-20",
  "maxParticipants": 100
}
```

**Request 4: Get All Events**
- Method: `GET`
- URL: `http://localhost:8082/api/events`

**Request 5: Verify Services Running**
- Method: `GET`
- URL: `http://localhost:8761` (Eureka Dashboard)

---

## 🐛 Troubleshooting

### ❌ Error: "Connection refused" for MySQL
**Solution:**
```bash
# Check if MySQL is running
mysql -h localhost -u root -p
# Enter password: <your_mysql_password>

# If connection fails, start MySQL service on Windows:
net start MySQL80
```

### ❌ Error: "Unknown database 'volunteer_db'"
**Solution:**
```sql
mysql -h localhost -u root -p
CREATE DATABASE volunteer_db;
EXIT;
```

### ❌ Error: "No spring.config.import property has been defined"
**Solution:** Config Server must be running. Start it in Terminal 2 before User/Event services.

### ❌ Error: "Failed to register with Eureka"
**Solution:** Eureka Server must be running first. Start it in Terminal 1.

### ❌ Port Already in Use
```bash
# Find process using port
netstat -ano | findstr :8081
# Kill process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### ❌ "Access denied for user 'root'"
**Solution:** Password is wrong. Verify your local MySQL password or DB_PASSWORD environment variable

---

## 📊 Service Status Dashboard

**Check Eureka Dashboard:**
```
http://localhost:8761
```

You should see:
- ✅ Eureka Server itself
- ✅ USER-SERVICE (Port 8081) - Status: UP
- ✅ EVENT-SERVICE (Port 8082) - Status: UP
- ✅ API-GATEWAY (Port 8080) - Status: UP

---

## 📝 Notes

- **JWT Tokens** expire after a configured time. Login again to get a new token.
- **Hibernate DDL** is set to `update` mode - tables are created automatically.
- **All dates** should be in format: `YYYY-MM-DD` (e.g., `2026-03-15`)
- **Passwords** must be strong (uppercase, lowercase, numbers, special chars)

---

## 📚 Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Backend Language |
| Spring Boot | 3.3.5 | Framework |
| Spring Cloud | 2023.0.3 | Microservices |
| Spring Data JPA | Latest | Database Access |
| Spring Security | Latest | Authentication |
| JWT | 0.11.5 | Token Generation |
| MySQL | 8.0+ | Database |
| Maven | 3.8+ | Build Tool |
| Lombok | Latest | Boilerplate Reduction |

---

## 🤝 Support

For issues or questions:
1. Check the **Troubleshooting** section above
2. Verify all services are running using Eureka Dashboard
3. Check MySQL database connection
4. Review service logs in terminal windows

---

## ✅ Final Checklist

Before deploying:
- [ ] MySQL database `volunteer_db` created
- [ ] All 5 services started in correct order
- [ ] Eureka Dashboard shows all services as UP
- [ ] Can register user via Postman
- [ ] Can login and get JWT token
- [ ] Can create event via Postman
- [ ] Data appears in MySQL database

---

**Happy volunteering! 🌟**
