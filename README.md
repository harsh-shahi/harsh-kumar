# 🤝 Web Platform for Volunteer Management and Outreach

A comprehensive **Spring Boot Microservices** application for managing volunteer events, registrations, and community outreach initiatives.

---

## 📋 Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Microservices](#microservices)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Running the Services](#running-the-services)
- [Database Configuration](#database-configuration)
- [API Endpoints](#api-endpoints)
- [Testing with Postman](#testing-with-postman)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Overview

A microservices-based platform that enables:
- ✅ **User Registration & Authentication** - JWT-based security
- ✅ **Event Management** - Create, update, delete volunteer events
- ✅ **Event Participation** - Volunteers can register for events
- ✅ **Notifications** - Automatic alerts for event registrations
- ✅ **API Gateway** - Single entry point for all services
- ✅ **Service Discovery** - Eureka-based service registration
- ✅ **Centralized Configuration** - Config Server for property management

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│              API Gateway (Port 8080)                │
│         Spring Cloud Gateway - Netty Server         │
└────────────────┬────────────────────────────────────┘
                 │
      ┌──────────┼──────────┐
      │          │          │
┌─────▼────┐ ┌──▼──────┐ ┌─▼──────────┐
│ User-Svc │ │Event-Svc│ │ Other APIs │
│ (8081)   │ │ (8082)  │ │            │
└─────┬────┘ └────┬────┘ └────────────┘
      │           │
      └───────────┴──────────┐
                             │
                    ┌────────▼────────┐
                    │  MySQL Database  │
                    │   volunteer_db   │
                    └──────────────────┘

      Eureka Server
      (8761 - Service Registry)
      
      Config Server
      (8888 - Configuration)
```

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
# Enter password: Qwertyuiop@09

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
- **Password**: `Qwertyuiop@09`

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
# Enter password: Qwertyuiop@09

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
**Solution:** Password is wrong. Verify MySQL password is `Qwertyuiop@09`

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