# North Star Metric

# North-Star Metric: On-Time Fleet Readiness Rate

## Definition

On-time fleet readiness rate is the percentage of eligible scheduled departures for which a vehicle satisfies its agreed readiness criteria by its required departure time.

\[
\text{Readiness Rate} =
\frac{\text{Eligible departures ready on time}}
{\text{All eligible departures}}
\times 100
\]

## Eligibility

A departure is eligible when:
- a valid departure requirement exists;
- the required readiness condition is defined;
- the departure falls within the reporting window; and
- the observation is not excluded by an approved, documented data-quality rule.

Exclusions must be visible in reporting and cannot be used to conceal failures.

## Readiness condition

The product must define readiness per customer workflow. A default candidate is that measured or validated SoC meets the required target by departure time, with sufficiently fresh state data.

## Guardrail metrics

- Grid-constraint violations.
- Missed departures.
- Unsafe or unauthorized charging commands.
- Cost per delivered kWh.
- Data freshness and completeness.
- Schedule feasibility.

## Segmentation

Report by tenant, depot, fleet, vehicle category, day, and departure window when data volume and access rights permit.

## Interpretation

A higher readiness rate is valuable only when guardrails remain acceptable. The metric must not reward excluding difficult vehicles, lowering target SoC without authorization, or treating stale telemetry as proof of readiness.