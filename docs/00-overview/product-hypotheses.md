# Product Hypotheses

# Product Hypotheses

| ID | Hypothesis | Validation | Success signal | Risk |
|---|---|---|---|---|
| H-01 | Constraint-aware scheduling improves readiness versus the current process. | Shadow-mode comparison followed by a controlled pilot. | Higher readiness without guardrail violations. | Incomplete or inaccurate inputs. |
| H-02 | Price-aware scheduling reduces energy cost. | Compare against a normalized baseline. | Lower cost per delivered kWh with readiness preserved. | Price volatility and different operating conditions. |
| H-03 | Early station-failure detection reduces disruption. | Replay incident history and run a pilot. | Lower time to detect and recover. | Alert fatigue. |
| H-04 | Forecasts improve planning beyond simple historical baselines. | Time-based backtesting. | Better forecast error and useful operational impact. | Data drift. |
| H-05 | Explanations improve schedule acceptance. | Usability tests and override analysis. | Higher acceptance and fewer unexplained overrides. | Excessive explanation complexity. |
| H-06 | Unified dashboards reduce manual coordination. | Time-and-motion study. | Reduced time spent on recurring tasks. | Poor workflow fit. |
| H-07 | Replanning can recover from operational changes. | Simulated outages and live shadow tests. | Faster feasible recovery plans. | Cascading changes or oscillation. |

## Experiment standards

Each experiment must define a baseline, cohort, observation window, guardrails, instrumentation, and decision threshold before results are reviewed.

Do not describe a hypothesis as validated merely because a demo works.