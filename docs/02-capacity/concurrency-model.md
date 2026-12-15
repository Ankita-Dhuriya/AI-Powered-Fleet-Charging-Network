# Concurrency Model

# Concurrency Model

## Concurrent operations
The system must safely support simultaneous telemetry updates, availability searches, reservations, charging-session transitions, allocation runs, and background forecasts.

## Correctness controls
- Use database transactions and uniqueness constraints for authoritative reservation invariants.
- Use idempotency keys for retryable client commands that may create side effects.
- Use optimistic version checks or explicit locking where concurrent updates could overwrite newer state.
- Partition event processing by a stable aggregate key when per-aggregate ordering is required.
- Assume events can be delivered more than once; consumers must tolerate duplicates.
- Do not assume global ordering across topics, partitions, or services.
- Bound worker concurrency to protect downstream dependencies.

## Reservation invariant
A connector or capacity unit must not be committed to incompatible active reservations for overlapping time windows. Enforce this at the authoritative write boundary, not only in search results or a prior availability check.

## AI workloads
Optimization should operate on a versioned snapshot of relevant inputs. Before committing a proposed schedule, revalidate constraints against current authoritative state. If state has changed, recompute or reject the stale plan.

## Testing
Race identical and conflicting requests, inject timeouts after commit, replay events, and verify that no duplicate reservation or invalid session transition results.