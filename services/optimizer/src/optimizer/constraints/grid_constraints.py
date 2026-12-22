from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class GridConstraintResult:
    feasible: bool
    requested_power_kw: float
    maximum_power_kw: float
    violation: str | None = None


def validate_grid_constraint(
    *,
    requested_power_kw: float,
    maximum_power_kw: float,
    tolerance_kw: float = 1e-6,
) -> GridConstraintResult:
    if requested_power_kw < 0:
        raise ValueError("requested_power_kw cannot be negative")

    if maximum_power_kw <= 0:
        raise ValueError("maximum_power_kw must be positive")

    if tolerance_kw < 0:
        raise ValueError("tolerance_kw cannot be negative")

    feasible = requested_power_kw <= maximum_power_kw + tolerance_kw

    return GridConstraintResult(
        feasible=feasible,
        requested_power_kw=requested_power_kw,
        maximum_power_kw=maximum_power_kw,
        violation=(
            None
            if feasible
            else (
                f"Requested power {requested_power_kw:.3f} kW exceeds "
                f"grid limit {maximum_power_kw:.3f} kW"
            )
        ),
    )