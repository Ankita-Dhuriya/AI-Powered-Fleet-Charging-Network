from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class ConnectorConstraintResult:
    feasible: bool
    active_connectors: int
    connector_capacity: int
    violation: str | None = None


def validate_connector_constraints(
    *,
    active_connectors: int,
    connector_count: int,
    requested_connectors: int = 1,
) -> ConnectorConstraintResult:
    if connector_count <= 0:
        raise ValueError("connector_count must be positive")

    if active_connectors < 0:
        raise ValueError("active_connectors cannot be negative")

    if requested_connectors <= 0:
        raise ValueError("requested_connectors must be positive")

    available = connector_count - active_connectors
    feasible = available >= requested_connectors

    return ConnectorConstraintResult(
        feasible=feasible,
        active_connectors=active_connectors,
        connector_capacity=connector_count,
        violation=(
            None
            if feasible
            else (
                f"Insufficient connectors: requested={requested_connectors}, "
                f"available={max(available, 0)}"
            )
        ),
    )