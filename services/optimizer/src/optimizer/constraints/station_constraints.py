from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class StationConstraintResult:
    feasible: bool
    requested_power_kw: float
    station_power_kw: float
    active_connectors: int
    connector_count: int
    violations: tuple[str, ...] = ()


def validate_station_constraints(
    *,
    requested_power_kw: float,
    station_power_kw: float,
    active_connectors: int,
    connector_count: int,
) -> StationConstraintResult:
    if requested_power_kw < 0:
        raise ValueError("requested_power_kw cannot be negative")

    if station_power_kw <= 0:
        raise ValueError("station_power_kw must be positive")

    if active_connectors < 0:
        raise ValueError("active_connectors cannot be negative")

    if connector_count <= 0:
        raise ValueError("connector_count must be positive")

    violations: list[str] = []

    if requested_power_kw > station_power_kw + 1e-6:
        violations.append(
            f"requested power {requested_power_kw:.3f} kW exceeds "
            f"station capacity {station_power_kw:.3f} kW"
        )

    if active_connectors > connector_count:
        violations.append(
            f"active connectors {active_connectors} exceed "
            f"connector count {connector_count}"
        )

    return StationConstraintResult(
        feasible=not violations,
        requested_power_kw=requested_power_kw,
        station_power_kw=station_power_kw,
        active_connectors=active_connectors,
        connector_count=connector_count,
        violations=tuple(violations),
    )