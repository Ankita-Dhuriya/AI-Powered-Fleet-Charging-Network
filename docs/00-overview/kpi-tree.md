# Kpi Tree

# KPI Tree

## North-star outcome

**On-time fleet readiness rate**

The percentage of eligible vehicle departures for which the vehicle satisfies its defined readiness requirement by the required time.

## KPI hierarchy

On-time fleet readiness
- Charging plan quality
  - Schedule feasibility rate
  - Schedule acceptance rate
  - Replanning recovery time
- Charging execution
  - Session completion rate
  - Station availability
  - Telemetry freshness
- Requirement quality
  - Requirement completeness
  - Arrival and departure prediction error
  - Deadline-risk calibration

Cost efficiency
- Energy cost per delivered kWh
- Peak demand
- Charging during eligible low-price windows
- Cost savings against a comparable baseline

Operational reliability
- Mean time to detect incidents
- Mean time to recover
- Event processing lag
- Failed or duplicated command rate

AI quality
- Demand forecast MAE/WAPE
- Arrival prediction error
- Anomaly precision and recall
- Model drift and coverage

Platform trust
- Successful authorized operations
- Tenant isolation test pass rate
- Audit event completeness
- API availability and latency

## Measurement rules

1. Segment metrics by tenant, depot, fleet, and time period where authorized.
2. Report denominators and sample sizes.
3. Compare against equivalent operating conditions.
4. Separate leading indicators from realized outcomes.
5. Never improve cost metrics by silently degrading readiness or safety.
6. Track missing or stale telemetry as a data-quality signal.

## Ownership

Product owns metric definitions and decision criteria. Data and engineering teams own instrumentation correctness. Operations validates business interpretation.