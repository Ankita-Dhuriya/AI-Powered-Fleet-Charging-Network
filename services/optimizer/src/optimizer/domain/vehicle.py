from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Vehicle:
    vehicle_id: str
    battery_capacity_kwh: float
    current_soc_percent: float
    target_soc_percent: float
    departure_minute: int
    required_energy_kwh: float

    def __post_init__(self) -> None:
        if not self.vehicle_id.strip():
            raise ValueError("vehicle_id must not be blank")
        if self.battery_capacity_kwh <= 0:
            raise ValueError("battery capacity must be positive")
        if not 0 <= self.current_soc_percent <= 100:
            raise ValueError("current SOC must be between 0 and 100")
        if not 0 <= self.target_soc_percent <= 100:
            raise ValueError("target SOC must be between 0 and 100")
        if self.target_soc_percent < self.current_soc_percent:
            raise ValueError("target SOC cannot be below current SOC")
        if self.departure_minute < 0:
            raise ValueError("departure minute cannot be negative")
        if self.required_energy_kwh < 0:
            raise ValueError("required energy cannot be negative")