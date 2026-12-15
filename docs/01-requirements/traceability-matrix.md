# Traceability Matrix

# Requirements Traceability Matrix

This matrix connects requirements to implementation areas and verification evidence. Paths identify expected ownership areas; actual completion must be confirmed against the implementation and CI results.

| Requirement IDs | Capability | Implementation area | Verification evidence |
|---|---|---|---|
| BR-001, FR-020, FR-030 | Fleet readiness and requirements | `services/scheduler/`, `services/fleet/` | Schedule and requirement tests |
| BR-002, FR-030 | Price-aware optimization | `services/optimizer/`, energy inputs | Objective and optimization tests |
| BR-003, CON-003, FR-030 | Grid and station constraints | `services/optimizer/src/optimizer/constraints/` | Constraint and feasibility tests |
| FR-010, DR-004 | Telemetry ingestion | `services/telemetry/` | Validation and ingestion tests |
| FR-011, DR-007, REL-002 | Duplicate event handling | Telemetry and messaging components | Idempotency and concurrency tests |
| FR-012, DR-005, REL-004 | Freshness and state correctness | `services/vehicle-state/` | State projection and stale-event tests |
| FR-022, FR-042 | Station status and alerts | `services/station/`, `services/notification/` | Service and failure-recovery tests |
| FR-031, FR-032, REL-005 | Optimization outcome validation | `services/optimizer/` | Solver, validator, and infeasibility tests |
| AIR-001–AIR-012 | Model governance | `services/forecasting/`, `ml/` | Model evaluation and inference tests |
| SEC-001–SEC-014 | Security and tenant isolation | `shared/auth/`, `services/identity/`, `services/gateway/` | Security and authorization tests |
| OBS-001–OBS-010 | Observability | `shared/logging/`, `shared/tracing/`, `config/observability/` | Telemetry checks and alert tests |
| PERF-001–PERF-007 | Performance | `tests/load/`, `tests/performance/` | Reproducible workload reports |
| REL-008–REL-011 | Recovery and operations | `scripts/database/`, `infra/`, `docs/` | Restore, chaos, and runbook evidence |
| CMP-001–CMP-010 | Compliance governance | Documentation and operating procedures | Approved assessments and retained evidence |

## Status convention

- **Not started:** no implementation evidence.
- **In progress:** implementation exists but acceptance is incomplete.
- **Implemented:** code is present.
- **Verified:** acceptance evidence has been reviewed.
- **Accepted:** accountable owner has approved the result.

Do not mark a requirement verified merely because a file exists. Link test reports, review records, or production evidence when available.