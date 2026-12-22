# Telemetry Service

The Telemetry Service is the ingestion boundary for vehicle, battery, and charging telemetry.

## Responsibilities

- Validate incoming telemetry.
- Enforce tenant and vehicle identity boundaries.
- Deduplicate telemetry using the telemetry event ID.
- Normalize timestamps and measurements.
- Publish validated telemetry to Kafka.
- Provide health and readiness endpoints.

## Reliability

Telemetry ingestion is designed to be idempotent. Duplicate event identifiers are acknowledged without producing a second Kafka event.

## Event flow

```text
Vehicle / Simulator
        |
        v
TelemetryController
        |
        v
TelemetryValidationService
        |
        v
TelemetryDeduplicationService
        |
        v
TelemetryKafkaProducer
        |
        v
Kafka -> Vehicle State / Analytics / Forecasting