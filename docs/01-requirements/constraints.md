# Constraints

# Project and System Constraints

## CON-001 — Tenant isolation

Data access must remain scoped to the authenticated principal's authorized tenant and permissions.

## CON-002 — Physical charging constraints

A schedule must respect supported station, connector, vehicle, battery, power, and time-window constraints.

## CON-003 — Grid limits

Configured grid limits must not be exceeded by a published schedule unless an explicit, authorized operating policy permits the condition.

## CON-004 — Incomplete data

Missing or stale state must not be silently interpreted as current truth.

## CON-005 — Integration variability

Vehicle and charger capabilities vary. Supported integrations and capability mappings must be explicit.

## CON-006 — Solver limitations

Optimization may time out or return infeasible results. The service must represent these outcomes clearly.

## CON-007 — Event delivery

Distributed event processing may involve retries and duplicate delivery. Consumers must be designed for idempotency where logical effects require it.

## CON-008 — AI uncertainty

Forecasts may be inaccurate or unavailable. Deterministic constraints remain authoritative.

## CON-009 — Infrastructure portability

The initial infrastructure targets AWS and Kubernetes. Other environments require explicit adaptation and validation.

## CON-010 — Portfolio maturity

Documentation, simulations, and test definitions do not prove production readiness. Claims must reflect verified implementation and test evidence.