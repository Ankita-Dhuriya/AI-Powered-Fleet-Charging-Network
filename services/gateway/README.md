# API Gateway

The gateway is the public ingress point for the AI Fleet Charging Network.

## Responsibilities

- Request authentication
- Tenant-aware authorization context
- Correlation ID propagation
- Request logging
- Rate limiting
- CORS policy enforcement
- Backend routing
- Gateway health reporting

## Runtime

The service uses Spring Boot and Spring Cloud Gateway.

```bash
./gradlew bootRun