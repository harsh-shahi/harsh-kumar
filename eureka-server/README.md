# Eureka Server

## Overview
This is the **Service Registry** for the microservices architecture. All services register here for service discovery.

## Port
- **8761**

## Technologies
- Spring Boot 3.3.5
- Spring Cloud Netflix Eureka Server

## Running
```bash
cd eureka-server
mvn spring-boot:run
```

## Access
- **Dashboard**: http://localhost:8761
- Shows all registered services and their status

## Configuration
- **Port**: 8761
- **No database required**: Eureka is stateless
- Not registered as a client (register-with-eureka: false)

## Expected Startup
```
Started EurekaServerApplication in X seconds
```

## Services that Register Here
1. User Service (8081)
2. Event Service (8082)
3. API Gateway (8080)
4. Config Server (Optional)

## Troubleshooting
- If port 8761 is already in use, kill the process or change port in `application.yaml`
- Check http://localhost:8761 to verify services are UP
