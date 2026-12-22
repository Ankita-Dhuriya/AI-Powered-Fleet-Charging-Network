from __future__ import annotations

from dataclasses import dataclass
from typing import Any, Sequence

from optimizer.optimization.problem_builder import (
    OptimizationProblem,
    OptimizationProblemBuilder,
)
from optimizer.optimization.schedule_validator import (
    ScheduleValidationResult,
    ScheduleValidator,
)
from optimizer.solvers.cp_sat_solver import CPSATSolver, SolverResult
from optimizer.solvers.heuristic_solver import HeuristicSolver


@dataclass(frozen=True, slots=True)
class OptimizationResult:
    feasible: bool
    schedule_kw: list[float]
    objective_value: float
    solver: str
    violations: list[str]
    solver_status: str


class OptimizationService:
    """
    Coordinates problem construction, exact solving, fallback solving, and
    independent schedule validation.
    """

    def __init__(
        self,
        *,
        problem_builder: OptimizationProblemBuilder | None = None,
        validator: ScheduleValidator | None = None,
        exact_solver: CPSATSolver | None = None,
        fallback_solver: HeuristicSolver | None = None,
    ) -> None:
        self._problem_builder = (
            problem_builder or OptimizationProblemBuilder()
        )
        self._validator = validator or ScheduleValidator()
        self._exact_solver = exact_solver or CPSATSolver()
        self._fallback_solver = fallback_solver or HeuristicSolver()

    def optimize(
        self,
        *,
        vehicles: Sequence[Any],
        stations: Sequence[Any],
        grid_limit_kw: float,
    ) -> OptimizationResult:
        problem = self._problem_builder.build(
            vehicles=vehicles,
            stations=stations,
            grid_limit_kw=grid_limit_kw,
        )

        demand = [
            self._required_energy(vehicle)
            for vehicle in problem.vehicles
        ]

        solver_result = self._solve(
            demand_kw=demand,
            capacity_kw=problem.grid_limit_kw,
        )

        validation = self._validator.validate(
            schedule_kw=solver_result.schedule_kw,
            capacity_kw=problem.grid_limit_kw,
        )

        return OptimizationResult(
            feasible=solver_result.feasible and validation.valid,
            schedule_kw=solver_result.schedule_kw,
            objective_value=solver_result.objective_value,
            solver=(
                "cp_sat"
                if solver_result.solver_status != "FALLBACK"
                else "heuristic"
            ),
            violations=validation.violations,
            solver_status=solver_result.solver_status,
        )

    def _solve(
        self,
        *,
        demand_kw: Sequence[float],
        capacity_kw: float,
    ) -> SolverResult:
        result = self._exact_solver.solve(
            demand_kw=demand_kw,
            capacity_kw=capacity_kw,
        )

        if result.feasible:
            return result

        fallback = self._fallback_solver.solve(
            demand_kw=demand_kw,
            capacity_kw=capacity_kw,
        )

        return SolverResult(
            feasible=fallback.feasible,
            schedule_kw=fallback.schedule_kw,
            objective_value=fallback.unmet_demand_kw,
            solver_status="FALLBACK",
            elapsed_seconds=0.0,
        )

    @staticmethod
    def _required_energy(vehicle: Any) -> float:
        if isinstance(vehicle, dict):
            return float(vehicle.get("required_energy_kwh", 0.0))

        return float(
            getattr(vehicle, "required_energy_kwh", 0.0)
        )