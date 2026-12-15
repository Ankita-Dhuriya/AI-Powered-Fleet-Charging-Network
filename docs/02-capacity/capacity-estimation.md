# Capacity Estimation

# Capacity Estimation

## Method
Estimate demand from active fleets, vehicles per fleet, charging events per vehicle, API actions per workflow, and retained telemetry. Treat all numbers below as illustrative initial assumptions, not deployed-system measurements.

## Example planning scenario
| Input | Initial assumption |
|---|---:|
| Registered vehicles | 100,000 |
| Vehicles sending telemetry during a busy hour | 25,000 |
| Average telemetry interval for active vehicles | 30 seconds |
| Average API request rate | 500 requests/second |
| Short-duration peak multiplier | 3x |
| Forecast horizon | 24 hours |
| Optimization cadence | Every 5 minutes or on material state change |

At 25,000 active vehicles and one telemetry message every 30 seconds, the nominal telemetry rate is approximately 833 messages/second. A 3x burst would be approximately 2,500 messages/second before retries or duplicate delivery.

## Estimation formulae
- Telemetry rate = active reporting vehicles / reporting interval in seconds.
- Peak request rate = average request rate × peak multiplier.
- Storage growth = records per day × average stored bytes per record × retention days.
- Required replicas = measured workload demand / sustainable per-replica capacity, rounded up and adjusted for failure reserve.

## Validation
Measure throughput, p95/p99 latency, error rate, event lag, CPU, memory, database saturation, and cost per workload. Replace assumptions with measured values after repeatable tests.