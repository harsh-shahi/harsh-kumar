# Event Service

## Overview
Manages **volunteer events, participations, and notifications** for the platform.

## Port
- **8082**

## Technologies
- Spring Boot 3.3.5
- Spring Data JPA
- Spring Cloud Eureka Client
- MySQL 8.0
- Lombok

## Running
```bash
cd event-service
mvn spring-boot:run
```

## Database Configuration
- **Database**: `volunteer_db` (MySQL)
- **Username**: root
- **Password**: <your_mysql_password>
- **Host**: localhost:3306

## Tables
- `events` - Volunteer event information
- `participations` - User registrations for events
- `notifications` - Automatic alerts for participations

## API Endpoints

### Create Event
```
POST /api/events
Content-Type: application/json

{
  "title": "Community Cleanup",
  "description": "Help clean up the park",
  "location": "Central Park",
  "eventDate": "2026-03-15",
  "maxParticipants": 50
}

Response: 201 Created - Event object with ID
```

### Get All Events
```
GET /api/events

Response: 200 OK - Array of Event objects
```

### Get Event by ID
```
GET /api/events/{id}

Response: 200 OK - Event object
```

### Update Event
```
PUT /api/events/{id}
Content-Type: application/json

{
  "title": "Updated Title",
  "maxParticipants": 75
  ... other fields
}

Response: 200 OK - Updated Event object
```

### Delete Event
```
DELETE /api/events/{id}

Response: 204 No Content
```

### Register for Event (Participation)
```
POST /api/participations
Content-Type: application/json

{
  "userId": 1,
  "eventId": 1
}

Response: Participation created + Notification sent automatically
```

### Get Event Notifications
```
GET /api/notifications

Response: Array of notifications
```

### Health Check
```
GET /actuator/health

Response: {"status":"UP"}
```

## Expected Startup
```
Started EventServiceApplication in X seconds
Eureka registry size: with 2 instances in zone us-east-1
```

## Key Features
- ✅ Full CRUD operations for events
- ✅ Event participation management
- ✅ Automatic notification creation when users register
- ✅ Validation and exception handling
- ✅ Automatic Eureka registration
- ✅ Transactional operations

## Architecture
- **Controller**: Handles HTTP requests
- **Service**: Business logic layer
- **Repository**: Database access layer
- **Entity**: JPA entities for database mapping
- **DTO**: Data transfer objects for API contracts

## Database Setup
```sql
mysql -h localhost -u root -p
USE volunteer_db;
SHOW TABLES;
DESC events;
DESC participations;
```

## Dependencies
- Spring Data JPA
- Spring Cloud Eureka Client
- Spring Cloud Config Client
- MySQL Connector
- Lombok

## Troubleshooting
- **"Unknown database"**: Create volunteer_db first
- **"Access denied"**: Check MySQL password
- **"Connection refused"**: MySQL service not running
- **Eureka not loading**: Config Server must be running before Event Service
- **Port 8082 in use**: Change port in application.yaml or kill process

## Date Format
All dates must be in format: `YYYY-MM-DD` (e.g., `2026-03-15`)
