# Reservation Confirmation

# Reservation Confirmation Workflow

## Purpose
Confirm a reservation only after validating that the requested charging capacity can be committed.

## Workflow
1. Receive a confirmation request for an eligible reservation.
2. Authenticate and authorize the caller.
3. Load the reservation and validate its current state.
4. Verify the requested time window and expiry conditions.
5. Revalidate station and connector eligibility.
6. Atomically validate and commit capacity using the authoritative mechanism.
7. Transition the reservation to the confirmed state.
8. Persist the result and idempotency information.
9. Publish the confirmation event or enqueue downstream notifications.
10. Return the canonical reservation state and identifier.

## Concurrency and retry behavior
- Competing confirmations must not overcommit capacity.
- A repeated confirmation request must not create a second commitment.
- A timeout with an ambiguous result requires a state lookup before retrying.
- Expiration and confirmation races must resolve through a defined concurrency rule.

## Failure cases
- Capacity no longer available: reject or return a documented conflict.
- Reservation expired: do not confirm.
- Persistence failure: do not report confirmation.
- Notification failure: preserve the confirmed state and retry notification through a durable mechanism where available.

## Acceptance criteria
Tests cover concurrent confirmation, duplicate requests, expired reservations, capacity changes, and downstream notification failure.