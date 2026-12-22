from optimizer.optimization.problem_builder import OptimizationProblemBuilder


def test_problem_builder_creates_problem() -> None:
    problem = OptimizationProblemBuilder().build(
        vehicles=[],
        stations=[],
        grid_limit_kw=100.0,
    )

    assert problem.grid_limit_kw == 100.0
    assert problem.vehicles == []