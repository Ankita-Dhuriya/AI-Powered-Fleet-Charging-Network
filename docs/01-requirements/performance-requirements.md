# Performance Requirements

# Performance Requirements

The following are initial engineering targets for validation, not claims of achieved performance. Production SLOs must be approved after representative load testing.

| ID | Workload | Proposed target |
|---|---|---|
| PERF-001 | Read-oriented API requests | p95 below 300 ms under agreed normal load |
| PERF-002 | Telemetry acceptance | p95 below 500 ms before asynchronous downstream processing |
| PERF-003 | Dashboard aggregate reads | p95 below 1 second for bounded queries |
| PERF-004 | Optimization | Return a result or explicit status within a configurable time budget |
| PERF-005 | Event consumers | Sustain agreed input rate without unbounded lag growth |
| PERF-006 | Recovery | Recover within the approved service-specific recovery objective |
| PERF-007 | Resource usage | Operate within defined CPU, memory, connection, and queue limits |

## Test requirements

- Define normal, peak, burst, and sustained workloads.
- Specify data volume, concurrency, arrival rate, and test duration.
- Measure p50, p95, p99, throughput, errors, saturation, and queue lag.
- Include warm-up and steady-state periods.
- Test with realistic database cardinality and tenant distribution.
- Record hardware, deployment configuration, software revision, and test artifacts.

## Optimization-specific requirements

Solver timeouts must be explicit. Performance improvements must not weaken feasibility validation or silently omit hard constraints.