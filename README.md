This comprehensive Uber Clone backend implements all requested features with industry-standard patterns and best practices!# Uber Clone Backend - Spring Boot Architecture

## Architecture Overview

```
├── api-gateway (Port 8080)
├── eureka-server (Port 8761)
├── common-grpc - Shared Library
├── user-service (Port 8081) - Monolithic Core
├── ride-service (Port 8082) - Microservice
├── notification-service (Port 8083) - Microservice
├── location-service (Port 8084) - Microservice
└── kafka-broker (Port 9092)
```

## Project Structure

```
uber-clone/
├── uber-clone/apigateway/
├── uber-clone/eureka/
├── uber-clone/user-service/
├── uber-clone/ride-service/
├── uber-clone/notification-service/
├── uber-clone/location-service/
├── uber-clone/grpc-common/
├── docker-compose.prod.yml
└── docker-compose.dev.yml



## Architecture Patterns Implemented

### ✅ Saga Pattern (Choreography)
- Event-driven communication between services
- Each service publishes events and reacts to events
- Implemented in Ride Service with RideRequestedEvent, RideAcceptedEvent, RideCompletedEvent

### ✅ Outbox Pattern
- OutboxEvent entity stores events before publishing
- OutboxProcessorService polls and publishes events to Kafka
- Ensures reliable event delivery

### ✅ Idempotency
- Idempotency keys in ride requests
- Redis-based idempotency checking
- Prevents duplicate ride requests

### ✅ Circuit Breaker
- Resilience4j circuit breakers in API Gateway
- Fallback endpoints for service failures
- Prevents cascading failures

### ✅ API Gateway Pattern
- Single entry point for all requests
- JWT authentication and authorization
- Request routing to microservices

### ✅ Service Discovery
- Eureka Server for service registration
- Dynamic service discovery
- Load balancing

---

## Key Features Summary

✅ **Authentication**: Phone number + OTP via WhatsApp (Twilio)
✅ **JWT**: Token-based authentication with role-based access
✅ **User Roles**: Rider, Driver, Admin
✅ **Ride Matching**: Location-based driver matching using Redis Geospatial
✅ **Fare Calculation**: Distance-based fare using Haversine formula
✅ **Real-time Location**: Redis for tracking driver locations
✅ **Notifications**: WhatsApp notifications via Twilio for ride events
✅ **Event-Driven**: Kafka for asynchronous event processing
✅ **Saga Pattern**: Choreography-based saga for ride workflow
✅ **Outbox Pattern**: Reliable event publishing
✅ **Idempotency**: Duplicate request prevention
✅ **Circuit Breaker**: Fault tolerance and resilience
✅ **gRPC**: High-performance inter-service communication
✅ **WebFlux**: Reactive programming for better scalability
✅ **Hybrid Architecture**: Monolithic User Service + Microservices

---

## Running the Application

### Start Infrastructure

```bash
# Start all infrastructure services
docker-compose up -d

# Verify services are running
docker-compose ps
```

### Step 2: Build All Services

```bash
# From parent directory
mvn clean install -DskipTests
```

### Step 3: Start Services in Order

```bash
# Terminal 1 - Eureka Server
cd uber/uberclone.eureka
mvn spring-boot:run

# Terminal 2 - API Gateway (wait for Eureka to start)
cd uber/uberclone.apigateway
mvn spring-boot:run

# Terminal 3 - User Service
cd uber/uberclone.user-service
mvn spring-boot:run

# Terminal 4 - Ride Service
cd uber/uberclone.ride-service
mvn spring-boot:run

# Terminal 5 - Location Service
cd uber/uberclone.location-service
mvn spring-boot:run

# Terminal 6 - Notification Service
cd uber/uberclone.notification-service
mvn spring-boot:run
```

### Sample API Requests

#### 1. Authentication Flow

**Send OTP**
```bash
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "+1234567890"
  }'
```

**Verify OTP and Login**
```bash
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "+1234567890",
    "otpCode": "123456",
    "role": "RIDER",
    "name": "John Doe"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "uuid-here",
  "role": "RIDER"
}
```

#### 2. Update Driver Location

```bash
curl -X POST http://localhost:8080/api/locations/driver/update \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d 'latitude=40.7128&longitude=-74.0060&isAvailable=true'
```

#### 3. Request a Ride

```bash
curl -X POST http://localhost:8080/api/rides/request \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLocation": {
      "latitude": 40.7128,
      "longitude": -74.0060,
      "address": "Times Square, NY"
    },
    "dropLocation": {
      "latitude": 40.7589,
      "longitude": -73.9851,
      "address": "Central Park, NY"
    },
    "idempotencyKey": "unique-key-123"
  }'
```

Response:
```json
{
  "id": "ride-uuid",
  "riderId": "user-uuid",
  "pickupLocation": {...},
  "dropLocation": {...},
  "estimatedFare": 15.75,
  "distanceKm": 5.2,
  "status": "REQUESTED",
  "requestedAt": "2025-01-15T10:30:00"
}
```

#### 4. Accept Ride (Driver)

```bash
curl -X POST http://localhost:8080/api/rides/accept \
  -H "Authorization: Bearer DRIVER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "rideId": "ride-uuid"
  }'
```

#### 5. Start Ride

```bash
curl -X POST http://localhost:8080/api/rides/ride-uuid/start \
  -H "Authorization: Bearer DRIVER_JWT_TOKEN"
```

#### 6. Complete Ride

```bash
curl -X POST http://localhost:8080/api/rides/ride-uuid/complete \
  -H "Authorization: Bearer DRIVER_JWT_TOKEN"
```

#### 7. Get Nearby Drivers

```bash
curl -X POST http://localhost:8080/api/locations/nearby-drivers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 40.7128,
    "longitude": -74.0060,
    "radiusKm": 5.0
  }'
```

#### 8. Get Rider's Rides

```bash
curl -X GET http://localhost:8080/api/rides/rider \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 9. Get Driver's Rides

```bash
curl -X GET http://localhost:8080/api/rides/driver \
  -H "Authorization: Bearer DRIVER_JWT_TOKEN"
```
