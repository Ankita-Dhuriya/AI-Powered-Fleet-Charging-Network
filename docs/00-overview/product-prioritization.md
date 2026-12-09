# Product Prioritization

# Product Prioritization

## Method

Use a modified RICE model:

\[
\text{Priority Score} =
\frac{\text{Reach} \times \text{Impact} \times \text{Confidence}}
{\text{Effort}}
\]

Score each input on a documented scale. Confidence must reflect actual evidence, not enthusiasm.

## Mandatory overrides

Security, privacy, safety, data integrity, and production reliability requirements cannot be deferred solely because their RICE score is low.

## Initial priority order

| Priority | Capability | Rationale |
|---|---|---|
| P0 | Tenant isolation and authorization | Foundational trust boundary. |
| P0 | Reliable vehicle and station state | Optimization depends on valid inputs. |
| P0 | Charging constraints and feasibility validation | Prevent invalid schedules. |
| P0 | Auditability and observability | Required to operate and investigate incidents. |
| P1 | Charging requirement management | Establishes departure and energy needs. |
| P1 | Cost-aware optimization | Balances price and readiness. |
| P1 | Operational alerts and recovery | Handles changing conditions. |
| P1 | Core fleet and depot dashboards | Gives operators a consistent view. |
| P2 | Advanced demand and arrival forecasting | Improve decisions after baselines exist. |
| P2 | Advanced anomaly detection | Add value after data quality is established. |

## Decision record

For every prioritization decision, record the problem, evidence, expected outcome, effort estimate, dependencies, risks, owner, and review date.

Priorities are provisional and must be recalibrated after discovery and pilot evidence.