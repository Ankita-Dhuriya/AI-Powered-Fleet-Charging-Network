import numpy as np

from forecasting.models.arrival_model import ArrivalModel


def test_arrival_model_predicts_positive_minutes() -> None:
    rng = np.random.default_rng(42)

    features = rng.normal(0, 1, (100, 4))
    target = np.maximum(
        20 + features[:, 0] * 4,
        1,
    )

    model = ArrivalModel().fit(
        features,
        target,
    )

    predictions = model.predict(features[:10])

    assert len(predictions) == 10
    assert np.all(predictions >= 0)