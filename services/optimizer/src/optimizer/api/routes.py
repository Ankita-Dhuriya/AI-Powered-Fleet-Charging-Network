from __future__ import annotations

from uuid import uuid4

from fastapi import APIRouter, HTTPException

from optimizer.api.schemas import OptimizationRequest, OptimizationResponse
from optimizer.optimization.problem_builder import OptimizationProblemBuilder
from optimizer.optimization.schedule_validator import ScheduleValidator
from optimizer.solvers.cp_sat_solver import CPSATSolver

router = APIRouter(tags=["optimization"])

_builder = OptimizationProblemBuilder()
_validator = ScheduleValidator()
_solver = CPSATSolver(time_limit_seconds=10)


@router.post("/optimization/runs", response_model=OptimizationResponse)
def optimize(request: OptimizationRequest) -> OptimizationResponse:
    problem = _builder.build(
        vehicles=request.vehicles,
        stations=request.stations,
        grid_limit_kw=request.grid_limit_kw,
    )

    demand = [
        min(vehicle.required_energy_kwh, request.grid_limit_kw)
        for vehicle in request.vehicles
    ]

    result = _solver.solve(
        demand_kw=demand,
        capacity_kw=request.grid_limit_kw,
    )

    validation = _validator.validate(
        schedule_kw=result.schedule_kw,
        capacity_kw=request.grid_limit_kw,
    )

    if result.feasible and not validation.valid:
        raise HTTPException(
            status_code=500,
            detail="Solver returned a schedule that failed post-solve validation",
        )

    return OptimizationResponse(
        optimization_id=str(uuid4()),
        feasible=result.feasible and validation.valid,
        schedule_kw=result.schedule_kw,
        objective_value=result.objective_value,
        violations=validation.violations,
    )