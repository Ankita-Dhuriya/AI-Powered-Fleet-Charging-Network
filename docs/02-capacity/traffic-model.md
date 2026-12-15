# Traffic Model

# Traffic Model

## Traffic sources
1. Fleet and vehicle clients
2. Station and charging-operator integrations
3. Administrative users
4. Internal service-to-service requests
5. Telemetry publishers and event consumers
6. Scheduled forecasting and optimization jobs
7. Monitoring, health checks, and reconciliation workers

## Traffic characteristics
| Traffic type | Pattern | Main risk |
|---|---|---|
| User/API | Bursty, interactive | Tail latency |
| Telemetry | Frequent, high volume | Ingestion backlog |
| Domain events | Asynchronous, replayable | Lag and duplicate delivery |
| AI/batch | Compute-heavy, scheduled or triggered | Resource contention |
| Recovery | Sudden replay or reconnect | Retry amplification |

## Modeling requirements
Estimate arrival rate, payload size, fan-out, retry rate, tenant distribution, and peak-to-average ratio. Model read and write traffic separately. Include health checks, observability, and service-to-service calls in the total.

## Backpressure
Set bounded queues, timeouts, concurrency limits, and retry budgets. When a consumer falls behind, measure lag and catch-up capacity instead of assuming that adding replicas always improves throughput.

Traffic assumptions must be checked against the service catalog and integration contracts. Avoid treating a single average requests-per-second number as a complete workload description.