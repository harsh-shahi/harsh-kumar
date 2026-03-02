# Config Server

## Overview
This service provides **centralized configuration management** for all microservices.

## Port
- **8888**

## Technologies
- Spring Boot 3.3.5
- Spring Cloud Config Server

## Running
```bash
cd config-server
mvn spring-boot:run
```

## Configuration Location
- **Type**: Native (file-based)
- **Path**: `classpath:/config`
- Configuration files are stored in `src/main/resources/config/`

## Start Order
**MUST START AFTER Eureka Server (wait 10 seconds)**

Correct sequence:
1. Eureka Server (Terminal 1) → wait 10 seconds
2. Config Server (Terminal 2) ← START HERE
3. Other services (Terminals 3+)

## Expected Startup
```
Started ConfigServerApplication in X seconds
```

## How It Works
- User Service, Event Service, and API Gateway connect to this server on startup
- They fetch their configuration from the config server
- Configuration is loaded via `bootstrap.yaml` property: `spring.config.import`

## Properties Managed
- Database credentials
- Eureka server URL
- Port configurations
- Service-specific properties

## Configuration Files
Add property files in `src/main/resources/config/` directory with names like:
- `user-service.yml`
- `event-service.yml`
- `api-gateway.yml`

## Troubleshooting
- If services can't connect: Check Config Server is actually running
- Check bootstrap.yaml has `spring.config.import: optional:configserver:http://localhost:8888/`
- Logs should show "Started ConfigServerApplication"
