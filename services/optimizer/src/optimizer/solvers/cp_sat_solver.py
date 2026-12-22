from __future__ import annotations

from dataclasses import dataclass
from math import ceil
from time import monotonic
from typing import Sequence

from ortools.sat.python import cp_model


@dataclass(frozen=True, slots=True)
class SolverResult:
    feasible: bool
    schedule_kw: list[float]
    objective_value: float
    solver_status: str
    elapsed_seconds: float


class CPSATSolver:
    """
    Discrete charging solver backed by OR-Tools CP-SAT.

    Power is discretized into integer units to satisfy CP-SAT's integer
    modeling requirements. The discretization is deliberately explicit so
    callers know the numerical resolution used by the optimizer.
    """

    def __init__(
        self,
        *,
        time_limit_seconds: float = 10.0,
        power_resolution_kw: float = 0.1,
    ) -> None:
        if time_limit_seconds <= 0:
            raise ValueError("time_limit_seconds must be positive")

        if power_resolution_kw <= 0:
            raise ValueError("power_resolution_kw must be positive")

        self._time_limit_seconds = time_limit_seconds
        self._resolution = power_resolution_kw

    def solve(
        self,
        *,
        demand_kw: Sequence[float],
        capacity_kw: float,
    ) -> SolverResult:
        started = monotonic()

        if capacity_kw <= 0:
            raise ValueError("capacity_kw must be positive")

        if any(demand < 0 for demand in demand_kw):
            raise ValueError("Demand cannot be negative")

        if not demand_kw:
            return SolverResult(
                feasible=True,
                schedule_kw=[],
                objective_value=0.0,
                solver_status="EMPTY",
                elapsed_seconds=monotonic() - started,
            )

        scale = 1.0 / self._resolution
        capacity_units = floor_units(capacity_kw * scale)

        model = cp_model.CpModel()

        variables = [
            model.new_int_var(
                0,
                capacity_units,
                f"charging_power_{index}",
            )
            for index in range(len(demand_kw))
        ]

        model.add(
            sum(variables) <= capacity_units
        )

        demand_units = [
            ceil(max(demand, 0.0) * scale)
            for demand in demand_kw
        ]

        total_unmet = sum(
            max(demand_units[index] - variables[index], 0)
            for index in range(len(variables))
        )

        model.minimize(total_unmet)

        solver = cp_model.CpSolver()
        solver.parameters.max_time_in_seconds = self._time_limit_seconds
        solver.parameters.num_search_workers = 1

        status = solver.solve(model)
        elapsed = monotonic() - started

        feasible = status in {
            cp_model.OPTIMAL,
            cp_model.FEASIBLE,
        }

        if not feasible:
            return SolverResult(
                feasible=False,
                schedule_kw=[],
                objective_value=float("inf"),
                solver_status=solver.status_name(status),
                elapsed_seconds=elapsed,
            )

        schedule = [
            solver.value(variable) / scale
            for variable in variables
        ]

        objective = float(solver.objective_value()) / scale

        return SolverResult(
            feasible=True,
            schedule_kw=schedule,
            objective_value=objective,
            solver_status=solver.status_name(status),
            elapsed_seconds=elapsed,
        )


def floor_units(value: float) -> int:
    return max(int(value), 0)