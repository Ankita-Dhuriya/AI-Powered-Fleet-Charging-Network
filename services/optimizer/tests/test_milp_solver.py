from optimizer.solvers.milp_solver import MILPSolver


def test_milp_solver_respects_capacity() -> None:
    solver = MILPSolver(time_limit_seconds=2)

    result = solver.solve(
        demand_kw=[10.0, 20.0],
        capacity_kw=25.0,
    )

    assert result.feasible
    assert max(result.schedule_kw) <= 25.0