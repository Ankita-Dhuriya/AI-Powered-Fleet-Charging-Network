from optimizer.solvers.cp_sat_solver import CPSATSolver


def test_cp_sat_solver_can_solve_simple_problem() -> None:
    solver = CPSATSolver(time_limit_seconds=2)

    result = solver.solve(
        demand_kw=[10.0, 20.0],
        capacity_kw=30.0,
    )

    assert result.feasible
    assert sum(result.schedule_kw) <= 30.0