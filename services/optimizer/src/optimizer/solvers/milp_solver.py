from __future__ import annotations

from dataclasses import dataclass
from time import monotonic
from typing import Sequence

import pulp


@dataclass(frozen=True, slots=True)
class MILPResult:
    feasible: bool
    schedule_kw: list[float]
    objective_value: float
    solver_status: str
    elapsed_seconds: float


class MILPSolver:
    """Linear programming solver for continuous charging allocation."""

    def __init__(self, *, time_limit_seconds: int = 10) -> None:
        if time_limit_seconds <= 0:
            raise ValueError("time_limit_seconds must be positive")

        self._time_limit_seconds = time_limit_seconds

    def solve(
        self,
        *,
        demand_kw: Sequence[float],
        capacity_kw: float,
    ) -> MILPResult:
        started = monotonic()

        if capacity_kw <= 0:
            raise ValueError("capacity_kw must be positive")

        if any(demand < 0 for demand in demand_kw):
            raise ValueError("Demand cannot be negative")

        if not demand_kw:
            return MILPResult(
                feasible=True,
                schedule_kw=[],
                objective_value=0.0,
                solver_status="Empty",
                elapsed_seconds=monotonic() - started,
            )

        problem = pulp.LpProblem(
            "fleet_charging",
            pulp.LpMinimize,
        )

        variables = [
            pulp.LpVariable(
                f"charging_{index}",
                lowBound=0,
                upBound=float(capacity_kw),
                cat=pulp.LpContinuous,
            )
            for index in range(len(demand_kw))
        ]

        unmet = [
            pulp.LpVariable(
                f"unmet_{index}",
                lowBound=0,
                cat=pulp.LpContinuous,
            )
            for index in range(len(demand_kw))
        ]

        for index, demand in enumerate(demand_kw):
            problem += (
                variables[index] + unmet[index] >= float(demand)
            )

        problem += (
            pulp.lpSum(variables) <= float(capacity_kw)
        )

        problem += pulp.lpSum(unmet)

        solver = pulp.PULP_CBC_CMD(
            msg=False,
            timeLimit=self._time_limit_seconds,
        )

        problem.solve(solver)

        status = pulp.LpStatus[problem.status]
        elapsed = monotonic() - started

        feasible = status in {"Optimal", "Feasible"}

        if not feasible:
            return MILPResult(
                feasible=False,
                schedule_kw=[],
                objective_value=float("inf"),
                solver_status=status,
                elapsed_seconds=elapsed,
            )

        schedule = [
            float(variable.value() or 0.0)
            for variable in variables
        ]

        return MILPResult(
            feasible=True,
            schedule_kw=schedule,
            objective_value=float(pulp.value(problem.objective) or 0.0),
            solver_status=status,
            elapsed_seconds=elapsed,
        )