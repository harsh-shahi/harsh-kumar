# Web Platform for Volunteer Management and Outreach - Complete Instructions

**Last Updated: March 1, 2026**

---

## 📋 TABLE OF CONTENTS

1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Tech Stack](#tech-stack)
4. [Prerequisites](#prerequisites)
5. [Setup and Installation](#setup-and-installation)
6. [Database Configuration](#database-configuration)
7. [Running Services](#running-services)
8. [API Documentation](#api-documentation)
9. [Testing Guide](#testing-guide)
10. [Troubleshooting](#troubleshooting)
11. [Project Structure](#project-structure)
12. [Best Practices](#best-practices)

---

## PROJECT OVERVIEW

The **Web Platform for Volunteer Management and Outreach** is a microservices-based Spring Boot application designed to:
- Manage volunteers and volunteer registrations
- Handle event creation and management
- Process volunteer registrations for events
- Send automated notifications to users
- Provide secure JWT-based authentication
- Service discovery and configuration management

**Project Status**: Core implementation complete | Ready for testing and deployment

---

## ARCHITECTURE

### Microservices Topology

```
┌─────────────────────────────────────────────────────────┐
│                      CLIENT REQUESTS                    │
└────────────────────────┬────────────────────────────────┘
                        │
                        ▼
        ┌───────────────────────────────┐
        │   API GATEWAY (Port 8080)     │
        │  Spring Cloud Gateway         │
        │  Route Aggregation & Auth     │
        └────────────┬──────────────────┘
                     │
        ┌────────────┴──────────────┬────────────┐
        │                           │            │
        ▼                           ▼            ▼
    ┌──────────────┐        ┌──────────────┐  ┌──────────────┐
    │  USER SERVICE│        │EVENT SERVICE │  │OTHER SERVICES│
    │  (Port 8081) │        │ (Port 8082)  │  │   (Future)   │
    │              │        │              │  └──────────────┘
    │ Auth, Users  │        │Events, Notif │
    └──────┬───────┘        └──────┬───────┘
           │                       │
           └───────────┬──────────┘
                      │
           ┌──────────┴──────────┐
           │                     │
           ▼                     ▼
      ┌──────────────────┐  ┌─────────────────┐
      │  EUREKA SERVER   │  │  CONFIG SERVER  │
      │  (Port 8761)     │  │ (Port 8888)     │
      │  Service Registry│  │Configuration   │
      └──────────────────┘  └─────────────────┘
           ▲                      ▲
           │ Register             │ Properties
           │ Heartbeat            │ Load Config
           └──────────────────────┘
                      │
           ┌──────────┴──────────┐
           ▼                     ▼
        MySQL Database       Config Files
```

---

## MICROSERVICES DETAILS

### 1. EUREKA SERVER (Service Discovery)
**Port**: 8761  
**Purpose**: Central service registry and discovery  
**Configuration**:
- Does NOT register itself
- Acts as registry for all other services
- Health checks via heartbeat

### 2. CONFIG SERVER (Configuration Management)
**Port**: 8888  
**Purpose**: Centralized configuration management  
**Features**:
- Externalized configurations
- Version control for configs
- Dynamic property updates
- Property files stored in `config/` directory

### 3. API GATEWAY (Entry Point)
**Port**: 8080  
**Purpose**: Single entry point for all client requests  
**Features**:
- Route aggregation
- Load balancing (via Eureka)
- Request filtering and transformation
- Security and authentication layer
- Routes incoming requests to appropriate microservices

**Routing Configuration**:
```
/users/** → USER-SERVICE (Port 8081)
/events/** → EVENT-SERVICE (Port 8082)
/notifications/** → EVENT-SERVICE (Port 8082)
```

### 4. USER SERVICE (Authentication & User Management)
**Port**: 8081  
**Database**: MySQL `volunteer_db`  
**Purpose**: User registration, authentication, and JWT token generation  
**Features**:
- ✅ User Registration with BCrypt password encryption
- ✅ User Login with JWT token generation
- ✅ User entity with username, email, password, role
- ✅ Role-based access (ROLE_ORGANIZER, ROLE_VOLUNTEER)
- ⏳ User profile management (planned)

### 5. EVENT SERVICE (Event & Participation Management)
**Port**: 8082  
**Database**: MySQL `volunteer_db`  
**Purpose**: Event CRUD, volunteer registration, notifications  
**Status**: ✅ Fully implemented  

**Features**:
- ✅ Complete Event CRUD (Create, Read, Update, Delete)
- ✅ Volunteer registration for events
- ✅ Participation tracking with max participants limit
- ✅ Automatic notification creation on registration
- ✅ Notification retrieval by email
- ✅ Clean layered architecture (controller → service → repository)
- ✅ Comprehensive exception handling
- ✅ DTOs for API contracts

---

## TECH STACK

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 17 (LTS) |
| **Framework** | Spring Boot | 3.3.5 - 3.5.11 |
| **Spring Cloud** | Spring Cloud | 2023.0.3 - 2025.0.1 |
| **API Gateway** | Spring Cloud Gateway | Latest |
| **Service Discovery** | Netflix Eureka | Latest |
| **Config Server** | Spring Cloud Config | Latest |
| **Database** | MySQL | 8.x |
| **ORM** | JPA/Hibernate | Latest |
| **Security** | Spring Security | 6.x |
| **Authentication** | JWT (JJWT) | 0.11.x+ |
| **Validation** | Spring Validation | Latest |
| **Build Tool** | Apache Maven | 3.6+ |
| **Utilities** | Lombok | Latest |
| **RPC** | OpenFeign | Latest |

---

## PREREQUISITES

### System Requirements
- **OS**: Windows 10+, macOS 10.12+, or Linux (Ubuntu 18+)
- **RAM**: 8GB minimum (16GB recommended)
- **Storage**: 5GB free space
- **Network**: Internet connection required for Maven dependencies

### Required Software

1. **Java Development Kit (JDK) 17**
   ```bash
   # Verify Java installation
   java -version
   # Should output: openjdk version "17.x.x"
   ```

2. **Apache Maven 3.6+**
   ```bash
   # Verify Maven installation
   mvn -version
   # Should output: Apache Maven 3.6.x
   ```

3. **MySQL Server 8.0+**
   ```bash
   # Verify MySQL installation
   mysql --version
   # Should output: mysql Ver 8.0.x
   ```

4. **Git** (for version control)
   ```bash
   git --version
   ```

### IDE (Recommended)
- IntelliJ IDEA 2023+
- Visual Studio Code with Java extensions
- Eclipse IDE 2022+

---

## SETUP AND INSTALLATION

### Step 1: Clone/Extract Project

```bash
cd d:\
# Navigate to project root
cd Web-Platform-for-Volunteer-Management-and-Outreach_Feb_Batch-8_2026
```

### Step 2: Create MySQL Database

```bash
# Start MySQL server
# On Windows:
net start MySQL80

# On macOS:
brew services start mysql

# On Linux:
sudo systemctl start mysql
```

```sql
# Connect to MySQL
mysql -u root -p

# Create database and user
CREATE DATABASE IF NOT EXISTS volunteer_db;
CREATE USER 'volunteer_user'@'localhost' IDENTIFIED BY 'volunteer_password';
GRANT ALL PRIVILEGES ON volunteer_db.* TO 'volunteer_user'@'localhost';
FLUSH PRIVILEGES;

# Or use default (root/root)
CREATE DATABASE volunteer_db;
```

### Step 3: Build All Services

```bash
# Build entire project (all microservices)
mvn clean install

# Build individual service
cd event-service
mvn clean install

cd user-service
mvn clean install

cd api-gateway
mvn clean install

cd eureka-server
mvn clean install

cd config-server
mvn clean install
```

---

## DATABASE CONFIGURATION

### Connection Details

**Database**: MySQL  
**Name**: volunteer_db  
**Host**: localhost  
**Port**: 3306  
**Username**: root (default)  
**Password**: root (default)

### Configuration in application.yaml

Each service has `application.yaml` configured:

**User Service** (`user-service/src/main/resources/application.yml`)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/volunteer_db
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

**Event Service** (`event-service/src/main/resources/application.yaml`)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/volunteer_db
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### Auto-Create Tables

Hibernate is configured with `ddl-auto: update`, so tables are created automatically on first run.

**Tables Created**:
- `users` - User accounts and credentials
- `events` - Event details
- `participations` - User registrations for events
- `notifications` - Notification messages

---

## RUNNING SERVICES

### CRITICAL: Start Services in This Order

Service startup order is important because of dependencies:

```
1. ⓵  EUREKA SERVER  (Service must be available first)
2. ⓶  CONFIG SERVER  (Configuration provider)
3. ⓷  USER SERVICE   (First business microservice)
4. ⓸  EVENT SERVICE  (Second business microservice)
5. ⓹  API GATEWAY    (Entry point - last to avoid routing errors)
```

### Method 1: Using Maven (Command Line)

**Terminal 1 - Eureka Server**
```bash
cd eureka-server
mvn spring-boot:run
# Expected output: ... Eureka started on port 8761
```

**Terminal 2 - Config Server**
```bash
cd config-server
mvn spring-boot:run
# Expected output: ... Config started on port 8888
```

**Terminal 3 - User Service**
```bash
cd user-service
mvn spring-boot:run
# Expected output: ... User Service started on port 8081
```

**Terminal 4 - Event Service**
```bash
cd event-service
mvn spring-boot:run
# Expected output: ... Event Service started on port 8082
```

**Terminal 5 - API Gateway**
```bash
cd api-gateway
mvn spring-boot:run
# Expected output: ... API Gateway started on port 8080
```

### Method 2: Using JAR Files

```bash
# Build JARs
mvn clean package

# Start services
java -jar eureka-server/target/eureka-server-0.0.1-SNAPSHOT.jar
java -jar config-server/target/config-server-0.0.1-SNAPSHOT.jar
java -jar user-service/target/user-service-0.0.1-SNAPSHOT.jar
java -jar event-service/target/event-service-0.0.1-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar
```

### Method 3: Using IDE

**IntelliJ IDEA**:
1. Open project
2. Right-click on service → Run 'ServiceNameApplication.main()'
3. Repeat for each service

**Visual Studio Code**:
1. Install Extension Pack for Java
2. Open debug view (Ctrl+Shift+D)
3. Create launch configuration for each service
4. Run from debug panel

### Verify Services Are Running

```bash
# Eureka Server Dashboard
curl http://localhost:8761

# Config Server
curl http://localhost:8888/health

# User Service
curl http://localhost:8081/api/users/test

# Event Service
curl http://localhost:8082/api/events

# API Gateway health
curl http://localhost:8080/actuator/health
```

---

## API DOCUMENTATION

### USER SERVICE APIs (Port 8081)

#### Authentication Endpoints

##### 1. Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_volunteer",
  "email": "john@example.com",
  "password": "secure_password_123",
  "role": "ROLE_VOLUNTEER"
}
```

**Response** (201 Created):
```
User Registered Successfully
```

**cURL Example**:
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_volunteer",
    "email": "john@example.com",
    "password": "secure_password_123",
    "role": "ROLE_VOLUNTEER"
  }'
```

##### 2. Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_volunteer",
  "password": "secure_password_123"
}
```

**Response** (200 OK):
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**cURL Example**:
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_volunteer",
    "password": "secure_password_123"
  }'
```

##### 3. Health Check
```http
GET /api/users/test
```

**Response** (200 OK):
```
Harsh your User-service
```

---

### EVENT SERVICE APIs (Port 8082)

#### Event Management Endpoints

##### 1. Create Event
```http
POST /api/events
Content-Type: application/json

{
  "title": "Beach Cleanup Drive",
  "description": "Help us clean the coastal beach",
  "location": "Coastal Beach Park",
  "eventDate": "2026-03-15",
  "maxParticipants": 50
}
```

**Response** (201 Created):
```json
{
  "id": 1,
  "title": "Beach Cleanup Drive",
  "description": "Help us clean the coastal beach",
  "location": "Coastal Beach Park",
  "eventDate": "2026-03-15",
  "maxParticipants": 50
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8082/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Beach Cleanup Drive",
    "description": "Help us clean the coastal beach",
    "location": "Coastal Beach Park",
    "eventDate": "2026-03-15",
    "maxParticipants": 50
  }'
```

##### 2. Get All Events
```http
GET /api/events
```

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "title": "Beach Cleanup Drive",
    "description": "Help us clean the coastal beach",
    "location": "Coastal Beach Park",
    "eventDate": "2026-03-15",
    "maxParticipants": 50
  },
  {
    "id": 2,
    "title": "Community Garden Project",
    "description": "Build and maintain community gardens",
    "location": "Downtown Garden",
    "eventDate": "2026-03-20",
    "maxParticipants": 30
  }
]
```

**cURL Example**:
```bash
curl http://localhost:8082/api/events
```

##### 3. Get Event by ID
```http
GET /api/events/{id}
```

**Example**:
```bash
curl http://localhost:8082/api/events/1
```

**Response** (200 OK):
```json
{
  "id": 1,
  "title": "Beach Cleanup Drive",
  "description": "Help us clean the coastal beach",
  "location": "Coastal Beach Park",
  "eventDate": "2026-03-15",
  "maxParticipants": 50
}
```

##### 4. Update Event
```http
PUT /api/events/{id}
Content-Type: application/json

{
  "title": "Beach Cleanup Drive - Updated",
  "description": "Help us clean the coastal beach",
  "location": "Coastal Beach Park",
  "eventDate": "2026-03-20",
  "maxParticipants": 60
}
```

**cURL Example**:
```bash
curl -X PUT http://localhost:8082/api/events/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Beach Cleanup Drive - Updated",
    "description": "Help us clean the coastal beach",
    "location": "Coastal Beach Park",
    "eventDate": "2026-03-20",
    "maxParticipants": 60
  }'
```

##### 5. Delete Event
```http
DELETE /api/events/{id}
```

**cURL Example**:
```bash
curl -X DELETE http://localhost:8082/api/events/1
```

**Response** (204 No Content)

#### Participation (Registration) Endpoints

##### 1. Register User for Event
```http
POST /api/events/{eventId}/register?email=user@example.com
```

**cURL Example**:
```bash
curl -X POST "http://localhost:8082/api/events/1/register?email=john@example.com"
```

**Response** (201 Created):
```json
{
  "id": 1,
  "eventId": 1,
  "userEmail": "john@example.com",
  "registrationDate": "2026-03-01T10:30:45"
}
```

**Error Response** (400 Bad Request) - If user already registered:
```json
{
  "timestamp": "2026-03-01T10:35:12",
  "status": 400,
  "error": "Bad Request",
  "message": "User is already registered for this event"
}
```

**Error Response** (400 Bad Request) - If event full:
```json
{
  "timestamp": "2026-03-01T10:35:12",
  "status": 400,
  "error": "Bad Request",
  "message": "Event has reached maximum participants limit"
}
```

##### 2. Get Event Participations
```http
GET /api/events/{eventId}/participations
```

**cURL Example**:
```bash
curl http://localhost:8082/api/events/1/participations
```

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "eventId": 1,
    "userEmail": "john@example.com",
    "registrationDate": "2026-03-01T10:30:45"
  },
  {
    "id": 2,
    "eventId": 1,
    "userEmail": "sarah@example.com",
    "registrationDate": "2026-03-01T10:35:20"
  }
]
```

##### 3. Get User Participations
```http
GET /api/events/participations/user/{email}
```

**cURL Example**:
```bash
curl http://localhost:8082/api/events/participations/user/john@example.com
```

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "eventId": 1,
    "userEmail": "john@example.com",
    "registrationDate": "2026-03-01T10:30:45"
  },
  {
    "id": 3,
    "eventId": 2,
    "userEmail": "john@example.com",
    "registrationDate": "2026-03-01T11:00:00"
  }
]
```

#### Notification Endpoints

##### 1. Get User Notifications
```http
GET /api/notifications/{email}
```

**cURL Example**:
```bash
curl http://localhost:8082/api/notifications/john@example.com
```

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "userEmail": "john@example.com",
    "message": "You have successfully registered for Beach Cleanup Drive",
    "createdAt": "2026-03-01T10:30:45"
  },
  {
    "id": 2,
    "userEmail": "john@example.com",
    "message": "You have successfully registered for Community Garden Project",
    "createdAt": "2026-03-01T11:00:00"
  }
]
```

---

## TESTING GUIDE

### Unit Tests

```bash
# Run all tests
mvn test

# Run tests for specific service
cd event-service
mvn test

# Run specific test class
mvn test -Dtest=EventServiceTests
```

### Integration Tests

```bash
# With Maven
mvn verify

# Start services in one terminal
mvn spring-boot:run

# Run API tests in another terminal
mvn test -DskipITs=false
```

### Manual API Testing with Postman

1. **Import Collection**:
   - Import the Postman collection from `postman/` directory
   - Or create requests manually

2. **Test Workflow**:
   ```
   Step 1: Register User
   POST /api/auth/register → Get confirmation
   
   Step 2: Login User
   POST /api/auth/login → Get JWT token
   
   Step 3: Create Event
   POST /api/events → Get event ID
   
   Step 4: Register for Event
   POST /api/events/{id}/register → Get participation ID
   
   Step 5: Get Notifications
   GET /api/notifications/{email} → View notifications
   ```

### Manual API Testing with cURL

**Complete Test Scenario**:
```bash
# 1. Register user
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "volunteer1",
    "email": "volunteer1@example.com",
    "password": "password123",
    "role": "ROLE_VOLUNTEER"
  }'

# 2. Create event
curl -X POST http://localhost:8082/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Tree Planting Drive",
    "description": "Plant 100 trees",
    "location": "City Forest",
    "eventDate": "2026-03-25",
    "maxParticipants": 20
  }'

# 3. Register user for event (ID=1, returns participation)
curl -X POST "http://localhost:8082/api/events/1/register?email=volunteer1@example.com"

# 4. View notifications
curl http://localhost:8082/api/notifications/volunteer1@example.com

# 5. Get all event details
curl http://localhost:8082/api/events/1

# 6. Get event participations
curl http://localhost:8082/api/events/1/participations
```

---

## TROUBLESHOOTING

### Issue 1: Eureka Server Not Starting

**Error**: `Failed to start Eureka Server`

**Solution**:
```bash
# Check if port 8761 is already in use
netstat -ano | findstr :8761

# Kill process using port 8761
taskkill /PID <PID> /F

# Restart Eureka
cd eureka-server && mvn spring-boot:run
```

### Issue 2: Services Not Registering with Eureka

**Error**: `Services not visible in Eureka dashboard`

**Solution**:
- Wait 30-60 seconds after service startup (heartbeat interval)
- Check service logs: `eureka.client.service-url.defaultZone`
- Verify Eureka is running on port 8761
- Check firewall settings

### Issue 3: MySQL Connection Error

**Error**: `java.sql.SQLException: Access denied for user 'root'@'localhost'`

**Solution**:
```bash
# Verify MySQL is running
mysql -u root -p

# Check credentials in application.yaml
# spring.datasource.username: root
# spring.datasource.password: root

# Reset MySQL password if needed
mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';"
```

### Issue 4: API Gateway Routes Not Working

**Error**: `404 Not Found` when calling API Gateway routes

**Solution**:
- Ensure services are registered in Eureka
- Check API Gateway routing configuration
- Verify load balancer is working: `http://localhost:8080/actuator/gateway/routes`

### Issue 5: Port Already in Use

**Error**: `Address already in use: 8080`

**Solution**:
```bash
# Windows - Find and kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# macOS/Linux - Find and kill process
lsof -i :8080
kill -9 <PID>
```

### Issue 6: Database Connect Timeout

**Error**: `Connection timeout, unable to reach database`

**Solution**:
```bash
# Start MySQL service
# Windows
net start MySQL80

# macOS
brew services start mysql

# Linux
sudo systemctl start mysql

# Verify MySQL is running
mysql -u root -p -e "SELECT 1;"
```

### Issue 7: Config Server Not Loading Properties

**Error**: `Could not locate PropertySource`

**Solution**:
- Ensure Config Server is running on port 8888
- Verify property files exist in `config/` directory
- Check `bootstrap.properties` in services

### Issue 8: Build Failures with Maven

**Error**: `[ERROR] Build failure`

**Solution**:
```bash
# Clear Maven cache
mvn clean install -U

# Check Java version
java -version  # Should be 17 or higher

# Check Maven version
mvn -version   # Should be 3.6+
```

---

## PROJECT STRUCTURE

```
Web-Platform-for-Volunteer-Management-and-Outreach_Feb_Batch-8_2026/
│
├── README.md                          # Project overview
├── instructions.md                    # This file
│
├── eureka-server/                     # Service Discovery
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/java/com/example/eureka_server/
│   │   └── EurekaServerApplication.java
│   └── src/main/resources/
│       └── application.yaml
│
├── config-server/                     # Centralized Configuration
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/java/com/example/config_server/
│   │   └── ConfigServerApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   └── config/                        # Configuration files
│
├── api-gateway/                       # API Gateway (Entry Point)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/java/com/example/api_gateway/
│   │   └── ApiGatewayApplication.java
│   └── src/main/resources/
│       └── application.yaml
│
├── user-service/                      # User & Authentication Service
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/java/com/example/user_service/
│   │   ├── UserServiceApplication.java
│   │   ├── controller/
│   │   │   └── AuthController.java
│   │   ├── model/
│   │   │   └── User.java
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   └── security/
│   │       ├── SecurityConfig.java
│   │       └── JwtUtil.java
│   ├── src/main/resources/
│   │   └── application.yml
│   └── src/test/
│       └── java/
│
├── event-service/                     # Event & Participation Service ✅ FULLY IMPLEMENTED
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/java/com/example/eventservice/
│   │   ├── EventServiceApplication.java
│   │   ├── entity/                    # JPA Entities
│   │   │   ├── Event.java
│   │   │   ├── Participation.java
│   │   │   └── Notification.java
│   │   ├── dto/                       # Data Transfer Objects
│   │   │   ├── EventDTO.java
│   │   │   ├── ParticipationDTO.java
│   │   │   └── NotificationDTO.java
│   │   ├── repository/                # Data Access Layer
│   │   │   ├── EventRepository.java
│   │   │   ├── ParticipationRepository.java
│   │   │   └── NotificationRepository.java
│   │   ├── service/                   # Business Logic Layer
│   │   │   ├── EventService.java
│   │   │   ├── ParticipationService.java
│   │   │   └── NotificationService.java
│   │   ├── controller/                # API Layer
│   │   │   ├── EventController.java
│   │   │   ├── ParticipationController.java
│   │   │   └── NotificationController.java
│   │   └── exception/                 # Exception Handling
│   │       ├── EventNotFoundException.java
│   │       ├── ParticipationException.java
│   │       └── GlobalExceptionHandler.java
│   ├── src/main/resources/
│   │   └── application.yaml
│   └── src/test/
│       └── java/
│
└── h_kumar/                           # project info/notes
```

---

## BEST PRACTICES

### 1. Port Management
- Always start services in the specified order
- Ensure no port conflicts
- Use unique ports for each service

### 2. Database
- Always backup database before major changes
- Use migrations for schema changes
- Keep connection pool settings optimized

### 3. Security
- Never commit credentials to Git
- Use environment variables for sensitive data
- Rotate JWT secrets regularly
- Enable HTTPS in production

### 4. Microservices
- Keep services loosely coupled
- Use API versioning when needed
- Implement circuit breakers for resilience
- Log all API calls for debugging

### 5. Development
- Use feature branches for development
- Write tests for new features
- Document API changes
- Perform code reviews before merging

### 6. Performance
- Enable caching for frequently accessed data
- Use pagination for large datasets
- Monitor service health and metrics
- Optimize database queries

### 7. Monitoring
- Check service logs regularly
- Monitor Eureka dashboard
- Track API response times
- Set up alerts for failures

---

## QUICK START CHECKLIST

- [ ] JDK 17 installed and verified
- [ ] Maven 3.6+ installed and verified
- [ ] MySQL server installed and running
- [ ] Database `volunteer_db` created
- [ ] Project files extracted/cloned
- [ ] Dependencies downloaded (`mvn clean install`)
- [ ] Eureka Server started (Port 8761)
- [ ] Config Server started (Port 8888)
- [ ] User Service started (Port 8081)
- [ ] Event Service started (Port 8082)
- [ ] API Gateway started (Port 8080)
- [ ] All services registered in Eureka
- [ ] Test endpoints with cURL/Postman
- [ ] API responses verified

---

## SUPPORT & DOCUMENTATION

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Spring Cloud Docs**: https://spring.io/projects/spring-cloud
- **JWT Guide**: https://jwt.io
- **Eureka Docs**: https://github.com/Netflix/eureka
- **MySQL Docs**: https://dev.mysql.com/doc

---

*For questions or issues, check the Troubleshooting section or review service logs.*
