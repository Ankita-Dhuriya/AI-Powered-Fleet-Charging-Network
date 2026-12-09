# Success Metrics

# Success Metrics

Targets below are proposed pilot goals, not measured performance claims. Establish baselines before using them as release commitments.

| Metric | Definition | Proposed initial goal | Guardrail |
|---|---|---|---|
| On-time readiness | Eligible departures ready by deadline / eligible departures | Improve by at least 5 percentage points against baseline | No unauthorized target relaxation |
| Energy cost | Cost per delivered kWh | Reduce by 5% against comparable baseline | Readiness must not deteriorate |
| Schedule feasibility | Validated feasible schedules / evaluated schedules | At least 99% of published schedules pass deterministic validation | Infeasible cases must be explicit |
| Telemetry freshness | Events received within the configured freshness threshold | At least 99% during normal connectivity | Stale state must be identifiable |
| API latency | Request duration at agreed boundaries | Define per endpoint and SLO | Track p95 and p99 |
| Availability | Successful eligible service time / eligible service time | Initial target 99.9% for critical APIs after production SLO review | Exclude downtime only under approved policy |
| Incident recovery | Time from incident start to restored service | Improve against baseline | No concealment of incident severity |
| Forecast quality | MAE/WAPE against time-based holdout | Beat a simple baseline | Report segment and horizon |
| Alert precision | True actionable alerts / all reviewed alerts | Establish during pilot | Monitor missed critical events |
| Schedule acceptance | Accepted recommendations / recommendations reviewed | Improve over baseline | Track overrides and reasons |

## Measurement governance

Each metric must have an owner, source, calculation, aggregation window, exclusions, data-quality checks, and review cadence.

A target is not achieved until the calculation is reproducible and the evidence is reviewed.