# API Gateway

## Overview
Acts as the **single entry point** for all client requests. Routes requests to appropriate microservices and implements load balancing.

## Port
- **8080**

## Technologies
- Spring Boot 3.3.5
- Spring Cloud Gateway
- Spring Cloud Eureka Client
- Netty (Async Web Server - NOT Tomcat)

## Running
```bash
cd api-gateway
mvn spring-boot:run
```

## Web Server
- **Netty** (Non-blocking, async server)
- Better for high throughput and concurrent connections
- Compare: Tomcat is blocking/synchronous

## Routes Configuration
Defined in `application.yaml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE
          predicates:
            - Path=/users/**
          filters:
            - RewritePath=/users/(?<segment>.*),/${segment}
        
        - id: event-service
          uri: lb://EVENT-SERVICE
          predicates:
            - Path=/events/**,/notifications/**
```

## How It Works
1. Client sends request to Gateway (8080)
2. Gateway examines the path
3. Routes to appropriate service via Eureka Load Balancing
4. Returns response to client

## Example Requests Through Gateway

### Register User (via Gateway)
```
POST http://localhost:8080/users/api/auth/register
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com",
  "password": "Pass@123",
  "role": "ROLE_VOLUNTEER"
}
```

### Get Events (via Gateway)
```
GET http://localhost:8080/events/api/events
```

### Create Event (via Gateway)
```
POST http://localhost:8080/events/api/events
Content-Type: application/json

{
  "title": "Beach Cleanup",
  "location": "Santa Monica Beach",
  "eventDate": "2026-04-20",
  "maxParticipants": 100,
  "description": "Clean up beach"
}
```

## Direct Service vs Gateway
You can call services **directly** OR through **gateway**:

**Direct (internal, faster):**
- User Service: http://localhost:8081/api/auth/...
- Event Service: http://localhost:8082/api/events/...

**Through Gateway (for clients, cleaner):**
- http://localhost:8080/users/api/auth/...
- http://localhost:8080/events/api/events/...

## Expected Startup
```
Started ApiGatewayApplication in X seconds
Netty started on port 8080 (http)
Registering application API-GATEWAY with eureka with status UP
```

## Key Features
- ✅ Request routing to microservices
- ✅ Load balancing via Eureka
- ✅ Path rewriting
- ✅ High-performance async processing
- ✅ Health check endpoints

## Route Matching
- `/users/**` → Routes to USER-SERVICE
- `/events/**` → Routes to EVENT-SERVICE
- `/notifications/**` → Routes to EVENT-SERVICE

## Dependencies
- Spring Cloud Gateway
- Spring Cloud Eureka Client
- Spring Cloud Config Client
- Netty (embedded)

## Troubleshooting
- **Port 8080 already in use**: Change port in application.yaml or kill process
- **"Netty started" not appearing**: Check for errors above startup logs
- **Routes not working**: Verify Eureka Server has the services registered
- **Service not found**: Make sure the target service is running and registered with Eureka

## Performance Notes
- Netty is async and non-blocking = better performance than Tomcat
- Can handle thousands of concurrent connections
- Ideal for API Gateway use case
