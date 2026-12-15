# Data Requirements

# Data Requirements

## DR-001 — Tenant ownership

Every tenant-owned entity and event MUST carry or resolve to an authorized tenant scope.

## DR-002 — Entity identity

Vehicles, fleets, depots, stations, connectors, sessions, requirements, schedules, and users MUST have stable identifiers.

## DR-003 — Timestamp semantics

Operational timestamps MUST use an unambiguous timezone convention. Event timestamps MUST distinguish occurrence time from processing time where both are required.

## DR-004 — Telemetry validation

Telemetry MUST validate identifiers, numeric ranges, units, event identity, and timestamp plausibility.

## DR-005 — Data freshness

Consumers MUST be able to determine when a vehicle or station state was last observed.

## DR-006 — Provenance

Forecasts, schedules, and analytics SHOULD identify relevant input windows, source versions, and model versions.

## DR-007 — Duplicate handling

The ingestion pipeline MUST define duplicate-event behavior and idempotency scope.

## DR-008 — Historical retention

Operational history MUST have documented retention, archival, and deletion rules.

## DR-009 — Data quality

Missingness, invalid values, out-of-order events, and schema failures MUST be observable.

## DR-010 — Analytics consistency

Business metrics MUST document units, aggregation rules, denominator, exclusions, and observation window.

## DR-011 — Access protection

Data access MUST be authorized by tenant and resource scope, including analytics and exports.

## DR-012 — Schema evolution

API, event, and persisted-data schema changes MUST be versioned and compatibility-reviewed.