from __future__ import annotations

from dataclasses import dataclass
from typing import Sequence


@dataclass(frozen=True, slots=True)
class ScheduleValidationResult:
    valid: bool
    violations: list[str]


class ScheduleValidator:
    """Post-solve safety validator.

    Solver output is never considered production-safe until it passes this
    independent validation layer.
    """

    def validate(
        self,
        *,
        schedule_kw: Sequence[float],
        capacity_kw: float,
        tolerance_kw: float = 1e-6,
    ) -> ScheduleValidationResult:
        if capacity_kw <= 0:
            raise ValueError("capacity_kw must be positive")

        if tolerance_kw < 0:
            raise ValueError("tolerance_kw cannot be negative")

        violations: list[str] = []

        for index, power in enumerate(schedule_kw):
            if power < -tolerance_kw:
                violations.append(
                    f"interval {index}: negative charging power {power}"
                )

        total_power = sum(max(float(power), 0.0) for power in schedule_kw)

        if total_power > capacity_kw + tolerance_kw:
            violations.append(
                f"total scheduled power {total_power:.6f} exceeds "
                f"capacity {capacity_kw:.6f}"
            )

        return ScheduleValidationResult(
            valid=not violations,
            violations=violations,
        )