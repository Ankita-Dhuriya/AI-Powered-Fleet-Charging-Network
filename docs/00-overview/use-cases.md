# Use Cases

# Product Use Cases

## UC-01 — Register fleet assets

**Actor:** Fleet manager.

Create and maintain fleets, depots, vehicles, battery profiles, and operating requirements.

**Outcome:** Valid, tenant-scoped fleet records.

## UC-02 — Ingest vehicle telemetry

**Actor:** Vehicle integration or simulator.

Submit vehicle state and measurements for validation, deduplication, and state projection.

**Outcome:** Fresh, traceable operational state.

## UC-03 — Manage charging requirements

**Actor:** Fleet operations manager.

Define target energy or SoC, availability window, departure deadline, and priority.

**Outcome:** A validated requirement for scheduling.

## UC-04 — View station availability

**Actor:** Depot operations manager.

Inspect station and connector state, capacity, and faults.

**Outcome:** Current charging availability is visible.

## UC-05 — Generate charging schedule

**Actor:** Scheduler or optimization service.

Evaluate vehicles, stations, deadlines, prices, and grid constraints.

**Outcome:** A feasible schedule or explicit infeasibility result.

## UC-06 — Replan after disruption

**Actor:** Operations manager or automated trigger.

Respond to connector failure, telemetry change, grid constraint, or urgent requirement.

**Outcome:** A revised plan with recorded changes and warnings.

## UC-07 — Investigate readiness risk

**Actor:** Fleet operations manager.

Inspect vehicles predicted to miss departure requirements.

**Outcome:** Prioritized risks with supporting data.

## UC-08 — Review energy cost

**Actor:** Energy analyst.

Compare planned and actual energy consumption and costs.

**Outcome:** Reproducible analysis against an explicit baseline.

## UC-09 — Administer tenant access

**Actor:** Authorized administrator.

Manage users, roles, policies, and access within an authorized scope.

**Outcome:** Controlled access and auditable changes.

## UC-10 — Monitor platform health

**Actor:** Technical operations engineer.

Inspect service health, processing lag, failures, and dependency status.

**Outcome:** Faster diagnosis and recovery.