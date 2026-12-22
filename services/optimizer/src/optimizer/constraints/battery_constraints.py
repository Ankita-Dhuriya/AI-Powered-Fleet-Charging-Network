from __future__ import annotations

from dataclasses import dataclass
from math import isfinite


@dataclass(frozen=True, slots=True)
class BatteryConstraintResult:
    feasible: bool
    required_energy_kwh: float
    maximum_deliverable_energy_kwh: float
    violation: str | None = None


def validate_battery_constraints(
    *,
    current_soc_percent: float,
    target_soc_percent: float,
    battery_capacity_kwh: float,
    charging_efficiency: float = 0.95,
    maximum_power_kw: float | None = None,
    duration_hours: float | None = None,
) -> BatteryConstraintResult:
    values = (
        current_soc_percent,
        target_soc_percent,
        battery_capacity_kwh,
        charging_efficiency,
    )

    if not all(isfinite(value) for value in values):
        raise ValueError("Battery constraint values must be finite")

    if not 0 <= current_soc_percent <= 100:
        raise ValueError("current_soc_percent must be between 0 and 100")

    if not 0 <= target_soc_percent <= 100:
        raise ValueError("target_soc_percent must be between 0 and 100")

    if target_soc_percent < current_soc_percent:
        return BatteryConstraintResult(
            feasible=False,
            required_energy_kwh=0.0,
            maximum_deliverable_energy_kwh=0.0,
            violation="Target SOC cannot be below current SOC",
        )

    if battery_capacity_kwh <= 0:
        raise ValueError("battery_capacity_kwh must be positive")

    if not 0 < charging_efficiency <= 1:
        raise ValueError("charging_efficiency must be in (0, 1]")

    required_energy = (
        battery_capacity_kwh
        * (target_soc_percent - current_soc_percent)
        / 100.0
    )

    if maximum_power_kw is None or duration_hours is None:
        return BatteryConstraintResult(
            feasible=True,
            required_energy_kwh=required_energy,
            maximum_deliverable_energy_kwh=required_energy,
        )

    if maximum_power_kw < 0 or duration_hours < 0:
        raise ValueError("Power and duration cannot be negative")

    deliverable = maximum_power_kw * duration_hours * charging_efficiency
    feasible = deliverable + 1e-9 >= required_energy

    return BatteryConstraintResult(
        feasible=feasible,
        required_energy_kwh=required_energy,
        maximum_deliverable_energy_kwh=deliverable,
        violation=None
        if feasible
        else "Available charging capacity cannot satisfy target SOC",
    )