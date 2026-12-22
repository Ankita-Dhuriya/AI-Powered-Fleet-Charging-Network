import numpy as np

from forecasting.models.demand_model import DemandModel


def test_demand_model_predicts_non_negative_values() -> None:
    rng = np.random.default_rng(42)

    features = rng.normal(0, 1, (100, 4))
    target = np.maximum(
        100 + features[:, 0] * 10,
        0,
    )

    model = DemandModel().fit(
        features,
        target,
    )

    predictions = model.predict(features[:5])

    assert len(predictions) == 5
    assert np.all(predictions >= 0)


def test_unfitted_demand_model_rejects_prediction() -> None:
    model = DemandModel()

    try:
        model.predict(np.zeros((1, 4)))
    except RuntimeError:
        pass
    else:
        raise AssertionError(
            "Expected RuntimeError",
        )