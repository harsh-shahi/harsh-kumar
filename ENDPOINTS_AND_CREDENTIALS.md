# Endpoints and Credentials Guide

This guide reflects the current local microservice setup.

## Base URLs

| Service | URL | Use |
|---|---|---|
| Eureka Server | `http://localhost:8761` | Service registry dashboard |
| Config Server | `http://localhost:8888` | Central config server |
| API Gateway | `http://localhost:8080` | Main API entry point |
| User Service | `http://localhost:8081` | Auth and profiles direct |
| Event Service | `http://localhost:8082` | Events, participation, notifications direct |

Use the API Gateway whenever possible:

```text
http://localhost:8080
```

## Startup Order

Start each service in a separate terminal:

```powershell
cd eureka-server
./mvnw.cmd spring-boot:run
```

```powershell
cd config-server
./mvnw.cmd spring-boot:run
```

```powershell
cd user-service
./mvnw.cmd spring-boot:run
```

```powershell
cd event-service
./mvnw.cmd spring-boot:run
```

```powershell
cd api-gateway
./mvnw.cmd spring-boot:run
```

## Credentials

### Database Credentials

| Item | Value |
|---|---|
| Database | `volunteer_db` |
| Host | `localhost` |
| Port | `3306` |
| Username | Set with `DB_USERNAME` |
| Password | Set with `DB_PASSWORD` |

The project reads database and JWT values from environment variables. For local development in PowerShell, set them before starting the services:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/volunteer_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your_mysql_password>"
$env:JWT_SECRET="replace-with-a-long-random-secret-at-least-256-bits"
```

For GitHub, commit `.env.example` only. Do not commit a real `.env` file.

### Application Login Credentials

There are no default application users hardcoded in the project. Create users with the register endpoint first, then login with the email and password you registered.

Suggested test credentials:

| Role | Email | Password |
|---|---|---|
| Volunteer | `volunteer@test.com` | `Password@123` |
| Organizer | `organizer@test.com` | `Password@123` |

Password rule: minimum 8 characters, with uppercase, lowercase, number, and special character.

## Authentication Flow

### Register Volunteer

```http
POST http://localhost:8080/api/v1/auth/register
Content-Type: application/json
```

```json
{
  "role": "VOLUNTEER",
  "email": "volunteer@test.com",
  "fullName": "Test Volunteer",
  "phone": "9876543210",
  "password": "Password@123",
  "profile": {
    "bio": "I like helping",
    "skills": ["teaching", "support"],
    "interests": ["education"]
  }
}
```

### Register Organizer

```http
POST http://localhost:8080/api/v1/auth/register
Content-Type: application/json
```

```json
{
  "role": "ORGANIZER",
  "email": "organizer@test.com",
  "fullName": "Test Organizer",
  "phone": "9876543211",
  "password": "Password@123"
}
```

### Login

```http
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "volunteer@test.com",
  "password": "Password@123"
}
```

Use protected endpoints with:

```http
Authorization: Bearer <accessToken>
```

### Refresh Token

```http
POST http://localhost:8080/api/v1/auth/refresh
Content-Type: application/json
```

```json
{
  "refreshToken": "<refreshToken>"
}
```

### Logout

```http
POST http://localhost:8080/api/v1/auth/logout
Content-Type: application/json
```

```json
{
  "refreshToken": "<refreshToken>"
}
```

## Gateway Routes

Current API Gateway routes:

| Gateway Path | Routes To |
|---|---|
| `/api/v1/auth/**` | User Service |
| `/api/v1/me/**` | User Service |
| `/api/v1/organizers/**` | User Service |
| `/api/v1/events/**` | Event Service |
| `/api/v1/notifications/**` | Event Service |

Important: `/api/v1/participations/**` and `/api/v1/volunteers/**` are event-service endpoints, but the current gateway config does not explicitly route those paths. Call them directly on `http://localhost:8082` unless you add those paths to the gateway route.

## User/Profile Endpoints

| Method | Endpoint | Use | Auth |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Register volunteer or organizer | No |
| `POST` | `/api/v1/auth/login` | Login and receive tokens | No |
| `POST` | `/api/v1/auth/refresh` | Create a new access token | No |
| `POST` | `/api/v1/auth/logout` | Revoke refresh token | No |
| `GET` | `/api/v1/me` | Get current profile | Bearer token |
| `PATCH` | `/api/v1/me` | Update current profile | Bearer token |
| `GET` | `/api/v1/organizers/me/summary` | Organizer dashboard summary | Bearer token |

### Update Profile Body

```json
{
  "fullName": "Updated Name",
  "phone": "9876543210",
  "bio": "Updated bio",
  "skills": ["teaching", "mentoring"],
  "interests": ["education"],
  "organization": "Community Org",
  "website": "https://example.com"
}
```

## Event Endpoints

| Method | Endpoint | Use | Auth |
|---|---|---|---|
| `POST` | `/api/v1/events` | Create event | Bearer token |
| `GET` | `/api/v1/events` | List/search events | Bearer token/current service security |
| `GET` | `/api/v1/events/{eventId}` | Get event details | Bearer token/current service security |
| `PATCH` | `/api/v1/events/{eventId}` | Update event | Bearer token |
| `POST` | `/api/v1/events/{eventId}/cancel` | Cancel event | Bearer token |
| `GET` | `/api/v1/events/{eventId}/volunteers` | View signed-up volunteers | Bearer token |

### Create Event Body

```json
{
  "title": "Community Cleanup Drive",
  "description": "Help clean up the local park",
  "location": "Central Park",
  "city": "Pune",
  "latitude": 18.5204,
  "longitude": 73.8567,
  "eventDate": "2026-05-10T10:00:00",
  "eventEndDate": "2026-05-10T14:00:00",
  "maxParticipants": 50,
  "tags": ["cleanup", "environment"],
  "imageUrl": "https://example.com/image.jpg"
}
```

### List Events Query Params

```text
GET /api/v1/events?city=Pune&q=cleanup&availableOnly=true&page=0&limit=10
```

Supported query params:

| Param | Example | Use |
|---|---|---|
| `from` | `2026-05-01T00:00:00` | Start date filter |
| `to` | `2026-05-31T23:59:59` | End date filter |
| `city` | `Pune` | City filter |
| `tags` | `cleanup` | Present in controller signature |
| `q` | `cleanup` | Search text |
| `availableOnly` | `true` | Only open events |
| `page` | `0` | Page index |
| `limit` | `10` | Page size |

### Update Event Body

```json
{
  "title": "Updated Event Title",
  "description": "Updated description",
  "requiredVolunteers": 25,
  "status": "OPEN"
}
```

Valid event statuses:

```text
OPEN, CLOSED, CANCELLED, COMPLETED, DRAFT
```

### Cancel Event Body

```json
{
  "cancellationReason": "Weather conditions"
}
```

## Participation Endpoints

Use direct event-service base unless gateway routes are expanded:

```text
http://localhost:8082
```

| Method | Endpoint | Use | Auth |
|---|---|---|---|
| `POST` | `/api/v1/events/{eventId}/signup` | Volunteer signs up for event | Bearer token |
| `POST` | `/api/v1/participations/{participationId}/cancel` | Volunteer cancels participation | Bearer token |
| `GET` | `/api/v1/volunteers/me/participations` | Current volunteer participation history | Bearer token |
| `PATCH` | `/api/v1/participations/{participationId}` | Update participation status/role | Bearer token |

### Signup Body

```json
{
  "rolePreference": "Teaching assistant",
  "notes": "Available full day"
}
```

### Cancel Participation Body

```json
{
  "reason": "Personal emergency"
}
```

### Update Participation Body

```json
{
  "status": "ATTENDED",
  "rolePlayed": "Team Lead"
}
```

## Notification Endpoints

| Method | Endpoint | Use | Auth |
|---|---|---|---|
| `GET` | `/api/v1/notifications` | List notifications | Bearer token |
| `PATCH` | `/api/v1/notifications/{notificationId}` | Mark notification read | Bearer token |
| `POST` | `/api/v1/notifications/mark-all-read` | Mark all notifications read | Bearer token |
| `GET` | `/api/v1/notifications/unread-count` | Count unread notifications | Bearer token |

### Notification Query Params

```text
GET /api/v1/notifications?read=false&page=0&limit=10
```

### Mark Notification Body

```json
{
  "read": true
}
```

## Common Port Commands

Find a process using a port:

```powershell
netstat -ano | findstr :8081
```

Stop it:

```powershell
Stop-Process -Id <PID>
```
