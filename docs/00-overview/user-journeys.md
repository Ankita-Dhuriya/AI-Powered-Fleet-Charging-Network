# User Journeys

# User Journeys

## Journey A — Prepare the morning fleet

1. The operations manager opens the fleet dashboard.
2. The system displays planned departures and current vehicle state.
3. Readiness risks are identified.
4. Charging requirements and station availability are reviewed.
5. The optimizer proposes a schedule.
6. Deterministic validation checks constraints.
7. The manager reviews warnings and approves or overrides the plan.
8. Actual charging and readiness outcomes are measured.

**Success:** vehicles meet required departure conditions with fewer manual interventions.

## Journey B — Recover from station failure

1. A connector becomes unavailable.
2. The station service records the state change.
3. Affected assignments are identified.
4. The scheduler requests a revised plan.
5. Alternatives are checked against capacity, deadlines, and grid limits.
6. The operator reviews material changes.
7. The revised schedule is published with a version and audit trail.

**Success:** disruption is minimized and infeasibility is visible.

## Journey C — Reduce energy cost

1. An analyst reviews electricity prices and consumption history.
2. The optimizer evaluates eligible lower-cost time windows.
3. Readiness and grid constraints are enforced.
4. The operator reviews the proposed schedule.
5. Actual cost is compared with a normalized baseline.

**Success:** measurable savings without unacceptable readiness impact.

## Journey D — Investigate an anomaly

1. The platform detects an unusual observation or model score.
2. An alert includes the affected asset, timestamp, and evidence.
3. The operator checks telemetry freshness and recent state changes.
4. The issue is investigated or escalated.
5. The outcome is recorded for future evaluation.

**Success:** actionable anomalies are resolved before significant disruption.