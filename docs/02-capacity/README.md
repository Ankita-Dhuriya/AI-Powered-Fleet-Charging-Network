# Readme

# Capacity and Workload Engineering

## Purpose
Define the workload assumptions, capacity estimates, scaling policies, cost controls, and validation methods for the AI Fleet Charging Network.

Capacity figures in this directory are planning hypotheses until validated through representative load tests and production telemetry.

## Scope
- Request and event traffic
- Charging-session concurrency
- Forecasting and optimization workloads
- Database, cache, event-broker, and object-storage growth
- Peak-load behavior and reserve capacity
- Scaling, cost, and capacity risks

## Workload classes
| Class | Examples | Primary concern |
|---|---|---|
| Interactive | Search, availability, fleet and station queries | Latency |
| Transactional | Reservations, session transitions, allocation | Correctness and contention |
| Streaming | Telemetry and domain events | Throughput and lag |
| Batch/AI | Forecast generation and optimization | Completion time and compute cost |
| Operational | Health checks, metrics, reconciliation | Reliability |

## Planning rules
1. Model average and peak traffic separately.
2. Size transactional paths for contention, not just request volume.
3. Reserve capacity for retries, recovery, and rolling deployments.
4. Keep AI workloads from starving latency-sensitive APIs.
5. Revalidate assumptions after material product or traffic changes.

## Related documentation
- `docs/01-requirements/performance-requirements.md`
- `docs/01-requirements/reliability-requirements.md`
- `docs/03-architecture/scalability-architecture.md`
- `docs/14-testing/` for load and stress-test evidence, when available.