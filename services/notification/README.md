# Readme

# Notification Service

Production-oriented notification orchestration service for the AI Fleet Charging Network.

## Responsibilities

- Consume charging, schedule, fleet-readiness, and failure events.
- Convert domain events into user-facing notifications.
- Apply notification priority and deduplication.
- Render deterministic notification templates.
- Dispatch notifications through configured channels.
- Preserve event correlation and tenant context.
- Avoid exposing sensitive operational data in messages.

## Supported channels

- Email
- Push
- Simulated SMS

The SMS implementation is intentionally simulated for local and portfolio environments.

## Runtime

- Kotlin
- Spring Boot
- Java 21
- Kafka
- PostgreSQL-compatible persistence through the shared service architecture

## Reliability

Consumers should acknowledge Kafka records only after successful notification processing.

Notification creation is designed to be idempotent using the source event identifier as the natural deduplication key.

## Security

Tenant identity and correlation identifiers are propagated from the originating event. Notification content must not contain credentials, access tokens, or other secrets.