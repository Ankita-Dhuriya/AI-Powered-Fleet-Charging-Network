from __future__ import annotations

from math import isfinite


def calculate_degradation_cost(
    *,
    energy_kwh: float,
    battery_capacity_kwh: float,
    degradation_rate: float = 0.0001,
    depth_of_discharge: float = 1.0,
) -> float:
    """
    Estimates a normalized battery degradation objective.

    The function intentionally returns an objective value rather than a monetary
    cost. The optimizer can weight it against energy cost and deadline risk.
    """
    values = (
        energy_kwh,
        battery_capacity_kwh,
        degradation_rate,
        depth_of_discharge,
    )

    if not all(isfinite(value) for value in values):
        raise ValueError("Degradation inputs must be finite")

    if energy_kwh < 0:
        raise ValueError("energy_kwh cannot be negative")

    if battery_capacity_kwh <= 0:
        raise ValueError("battery_capacity_kwh must be positive")

    if degradation_rate < 0:
        raise ValueError("degradation_rate cannot be negative")

    if not 0 < depth_of_discharge <= 1:
        raise ValueError("depth_of_discharge must be in (0, 1]")

    equivalent_cycles = (
        energy_kwh / battery_capacity_kwh
    ) / depth_of_discharge

    return equivalent_cycles * degradation_rate