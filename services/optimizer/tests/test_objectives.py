from optimizer.optimization.objectives import ObjectiveWeights, calculate_objective


def test_objective_weights_are_positive() -> None:
    weights = ObjectiveWeights(
        energy_cost=1.0,
        deadline_risk=2.0,
        battery_degradation=0.5,
    )

    value = calculate_objective(
        energy_cost=10.0,
        deadline_risk=2.0,
        battery_degradation=4.0,
        weights=weights,
    )

    assert value == 16.0