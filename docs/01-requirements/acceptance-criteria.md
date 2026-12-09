# Acceptance Criteria

# Acceptance Criteria

Acceptance criteria define observable conditions for determining whether requirements are satisfied.

## AC-01 — Tenant isolation

Given a user authorized for tenant A, when the user requests tenant B's resource, then the request must be denied without disclosing protected resource data.

**Verification:** API integration tests, repository tests, and security tests.

## AC-02 — Telemetry validation

Given a telemetry event with invalid identifiers, invalid values, or an unsupported timestamp, when the event is submitted, then it must be rejected or quarantined according to the ingestion contract.

**Verification:** unit and contract tests.

## AC-03 — Duplicate telemetry

Given the same logical event is delivered repeatedly, when deduplication is applied, then the platform must not create duplicate logical effects.

**Verification:** integration and concurrency tests.

## AC-04 — Schedule feasibility

Given vehicle, station, connector, and grid constraints, when a schedule is published, then every assignment must pass deterministic validation.

**Verification:** property-based and integration tests.

## AC-05 — Infeasible optimization

Given mutually incompatible requirements, when optimization cannot find a valid plan, then the response must clearly indicate infeasibility and must not publish an invalid schedule.

**Verification:** solver tests and scenario tests.

## AC-06 — Station failure

Given an assigned connector becomes unavailable, when reconciliation runs, then affected assignments must be reevaluated and any infeasibility surfaced.

**Verification:** failure simulation and end-to-end tests.

## AC-07 — AI fallback

Given a forecast service is unavailable or returns invalid output, when optimization runs, then the system must use an explicitly approved fallback or return a controlled failure.

**Verification:** fault-injection tests.

## AC-08 — Auditability

Given an authorized user performs a sensitive administrative action, when the action completes, then the audit record must identify the actor, scope, action, outcome, and timestamp.

**Verification:** integration tests and audit review.

## AC-09 — Readiness measurement

Given eligible departure records and validated state observations, when the readiness metric is calculated, then numerator, denominator, exclusions, and observation window must be reproducible.

**Verification:** analytics tests.

## AC-10 — Operational health

Given a critical dependency fails, when health checks and telemetry are evaluated, then the degraded state must be observable and alertable within the configured detection objective.

**Verification:** chaos and observability tests.