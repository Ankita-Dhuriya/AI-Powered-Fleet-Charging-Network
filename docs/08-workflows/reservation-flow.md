# Reservation Flow

# Reservation Flow

## Purpose
Describe the end-to-end reservation lifecycle from request to confirmation, cancellation, expiration, or completion.

## Typical flow
1. The client submits a reservation request with vehicle, time window, and charging requirements.
2. The API validates identity, tenant access, and request fields.
3. Availability search returns eligible candidates.
4. The reservation workflow checks current authoritative capacity.
5. The service creates a pending reservation or directly confirms it according to the product contract.
6. Confirmation revalidates capacity and commits the required commitment.
7. A reservation event or durable downstream task communicates the result.
8. Notification services inform the relevant actor when configured.
9. Cancellation, expiration, or completion follows its own authorized state transition.
10. Capacity is reconciled after each material transition.

## State and ownership
The reservation service or designated domain owner is authoritative for reservation state. Search indexes and dashboards are derived views. The exact state names must match the domain implementation.

## Invariants
- A reservation cannot be confirmed against unavailable capacity.
- Duplicate commands do not create duplicate reservations or releases.
- Only permitted transitions are accepted.
- Tenant ownership is enforced.
- Every material state transition is traceable.

## Failure behavior
Handle timeouts, stale availability, capacity conflicts, duplicate messages, worker restarts, and downstream notification failures without assuming that an unsuccessful response means the underlying operation did not commit.

## Acceptance criteria
Validate the complete lifecycle, concurrency races, event redelivery, expiry, cancellation, and recovery from partial failures.