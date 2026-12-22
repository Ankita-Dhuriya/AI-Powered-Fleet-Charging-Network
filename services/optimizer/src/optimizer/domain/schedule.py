from __future__ import annotations

from dataclasses import dataclass
from typing import Iterable


@dataclass(frozen=True, slots=True)
class ScheduleWindow:
    start_minute: int
    end_minute: int

    def __post_init__(self) -> None:
        if self.start_minute < 0:
            raise ValueError("start minute cannot be negative")
        if self.end_minute <= self.start_minute:
            raise ValueError("schedule window must have positive duration")


@dataclass(frozen=True, slots=True)
class ScheduleConstraint:
    constraint_id: str
    name: str
    maximum_kw: float

    def __post_init__(self) -> None:
        if not self.constraint_id.strip():
            raise ValueError("constraint_id must not be blank")
        if not self.name.strip():
            raise ValueError("constraint name must not be blank")
        if self.maximum_kw <= 0:
            raise ValueError("constraint maximum must be positive")


@dataclass(frozen=True, slots=True)
class ChargingSchedule:
    vehicle_id: str
    power_kw: tuple[float, ...]
    windows: tuple[ScheduleWindow, ...]

    @classmethod
    def create(
        cls,
        vehicle_id: str,
        power_kw: Iterable[float],
        windows: Iterable[ScheduleWindow],
    ) -> "ChargingSchedule":
        if not vehicle_id.strip():
            raise ValueError("vehicle_id must not be blank")

        values = tuple(float(value) for value in power_kw)

        if any(value < 0 for value in values):
            raise ValueError("charging power cannot be negative")

        return cls(
            vehicle_id=vehicle_id,
            power_kw=values,
            windows=tuple(windows),
        )