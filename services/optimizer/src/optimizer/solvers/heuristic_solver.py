from __future__ import annotations

from dataclasses import dataclass
from typing import Sequence


@dataclass(frozen=True, slots=True)
class HeuristicResult:
    feasible: bool
    schedule_kw: list[float]
    unmet_demand_kw: float


class HeuristicSolver:
    """
    Deterministic greedy fallback.

    The heuristic is intended for degraded operation when an exact solver is
    unavailable or when a fast provisional schedule is preferable.
    """

    def solve(
        self,
        *,
        demand_kw: Sequence[float],
        capacity_kw: float,
    ) -> HeuristicResult:
        if capacity_kw <= 0:
            raise ValueError("capacity_kw must be positive")

        if any(demand < 0 for demand in demand_kw):
            raise ValueError("Demand cannot be negative")

        remaining = capacity_kw
        schedule: list[float] = []

        for demand in demand_kw:
            allocated = min(float(demand), remaining)
            schedule.append(allocated)
            remaining -= allocated

        unmet = sum(
            max(float(demand) - allocated, 0.0)
            for demand, allocated in zip(
                demand_kw,
                schedule,
                strict=True,
            )
        )

        return HeuristicResult(
            feasible=unmet <= 1e-9,
            schedule_kw=schedule,
            unmet_demand_kw=unmet,
        )