# Product Roadmap

# Product Roadmap

This roadmap is capability-based rather than a commitment to fixed release dates.

## Phase 1 — Foundation

**Capabilities**
- Tenant-aware identity and access.
- Fleet, vehicle, depot, station, and connector records.
- Telemetry ingestion and state projection.
- Core database, event contracts, observability, and audit trails.

**Exit criteria**
- Core entities are tenant-scoped.
- Telemetry is validated and traceable.
- Critical security and data-integrity tests pass.

## Phase 2 — Operational charging

**Capabilities**
- Charging requirements and sessions.
- Station status and availability.
- Schedule creation and versioning.
- Deterministic constraint validation.
- Operational dashboards and incident alerts.

**Exit criteria**
- Schedules are validated before use.
- Operators can inspect failures and recover.
- Readiness baseline instrumentation is available.

## Phase 3 — Optimization

**Capabilities**
- Grid- and station-aware allocation.
- Electricity-price objectives.
- Deadline and battery constraints.
- Schedule explanations and controlled replanning.

**Exit criteria**
- Feasibility is tested on representative scenarios.
- Results are compared with a documented baseline.
- Infeasible cases are reported explicitly.

## Phase 4 — AI-assisted decisions

**Capabilities**
- Demand and arrival forecasting.
- Anomaly detection.
- Prediction confidence and model monitoring.
- Shadow-mode recommendations.

**Exit criteria**
- Models outperform agreed baselines.
- Drift and fallback behavior are tested.
- AI output cannot bypass deterministic constraints.

## Phase 5 — Production scale

**Capabilities**
- Resilience and capacity improvements.
- Automated deployment and rollback.
- Multi-depot analytics.
- Additional integrations based on customer demand.

## Governance

Every phase requires product acceptance, technical review, operational readiness, security review, and evidence against defined exit criteria.