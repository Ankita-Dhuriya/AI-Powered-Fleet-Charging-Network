# Readme

# Scheduler Service

The Scheduler Service transforms charging requirements and live fleet/station state into versioned charging schedules.

## Responsibilities

- Create and update charging schedules.
- Track schedule versions.
- Assign vehicles to charging stations.
- Reconcile schedules when vehicle or station state changes.
- Prevent stale schedule versions from overwriting newer versions.
- Persist charging requirements and assignments.
- Publish schedule lifecycle events.

## Consistency

Schedule versions are monotonically increasing per schedule.

A schedule update must be based on the current persisted version. Stale updates are rejected rather than silently overwriting a newer schedule.

## Event inputs

- Vehicle state updates
- Connector/station status changes

## Event outputs

- `optimization.schedule.created`
- `optimization.schedule.updated`
- `optimization.schedule.cancelled`

## Reliability

Reconciliation is designed to be idempotent. Reprocessing an event must converge on the same schedule state.