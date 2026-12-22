# Readme

# Analytics Service

The Analytics Service provides tenant-scoped operational, energy, fleet, depot, and charging-cost analytics.

## Responsibilities

- Aggregate charging and energy consumption.
- Calculate charging costs.
- Report fleet utilization and readiness.
- Provide depot-level operational metrics.
- Keep analytical queries isolated from transactional application services.

## API areas

- `/api/v1/analytics/fleets`
- `/api/v1/analytics/energy`
- `/api/v1/analytics/depots`

All queries require a tenant context.

## Design

The service uses parameterized SQL through the analytics repository. Aggregations are intentionally performed close to the database to avoid transferring unnecessary raw telemetry.