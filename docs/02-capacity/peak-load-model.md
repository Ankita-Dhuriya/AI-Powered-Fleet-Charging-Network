# Peak Load Model

# Peak Load Model

## Peak drivers
Peak load may result from depot shift changes, vehicles returning together, tariff-window boundaries, station outages, fleet-wide schedule recalculation, telemetry reconnect storms, and delayed event replay.

## Model dimensions
- Sustained average load
- Busy-hour load
- Short burst multiplier and duration
- Number of simultaneously active vehicles
- Percentage of vehicles reporting after connectivity recovery
- Concurrent reservation and allocation operations
- Forecasting and optimization job fan-out

## Initial test profile
Use the estimation scenario in `capacity-estimation.md` as an initial hypothesis: 500 API requests/second average with a 3x short-duration peak, and approximately 833 telemetry messages/second for 25,000 active vehicles reporting every 30 seconds. Validate and revise these figures before treating them as capacity commitments.

## Burst behavior
- Apply backpressure before unbounded queues exhaust memory.
- Use bounded retries with jitter.
- Prioritize safety-critical session and reservation transitions over optional analytics refreshes.
- Avoid synchronized cache expiration and scheduled batch starts.
- Ensure reconnecting clients cannot overwhelm authentication or state-update paths.

## Acceptance
Measure latency, error rate, queue lag, state freshness, and recovery time during the burst and after it ends.