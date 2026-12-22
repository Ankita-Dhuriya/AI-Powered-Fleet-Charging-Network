from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class DeadlineConstraintResult:
    feasible: bool
    required_minutes: float
    available_minutes: float
    violation: str | None = None


def validate_deadline_constraint(
    *,
    required_energy_kwh: float,
    charging_power_kw: float,
    arrival_minute: int,
    departure_minute: int,
    efficiency: float = 0.95,
) -> DeadlineConstraintResult:
    if required_energy_kwh < 0:
        raise ValueError("required_energy_kwh cannot be negative")

    if charging_power_kw <= 0:
        raise ValueError("charging_power_kw must be positive")

    if arrival_minute < 0:
        raise ValueError("arrival_minute cannot be negative")

    if departure_minute <= arrival_minute:
        raise ValueError("departure_minute must be after arrival_minute")

    if not 0 < efficiency <= 1:
        raise ValueError("efficiency must be in (0, 1]")

    required_minutes = (
        required_energy_kwh / (charging_power_kw * efficiency)
    ) * 60.0

    available_minutes = float(departure_minute - arrival_minute)

    feasible = required_minutes <= available_minutes + 1e-9

    return DeadlineConstraintResult(
        feasible=feasible,
        required_minutes=required_minutes,
        available_minutes=available_minutes,
        violation=(
            None
            if feasible
            else "Charging requirement cannot be completed before departure"
        ),
    )