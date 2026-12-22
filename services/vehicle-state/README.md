# Readme

# Vehicle State Service

Projects the latest vehicle telemetry into a low-latency Redis state store.

## Responsibilities

- Consume `vehicle.telemetry` events.
- Validate event ordering.
- Build the current vehicle state.
- Persist state in Redis.
- Expose state through the application service layer.
- Prevent stale telemetry from overwriting newer state.

## State model

```text
Telemetry
   |
   v
TelemetryConsumer
   |
   v
StateProjectionService
   |
   +----> VehicleStateService
   |
   v
Redis