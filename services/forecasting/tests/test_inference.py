import numpy as np

from forecasting.inference.anomaly_detector import AnomalyDetector
from forecasting.inference.arrival_predictor import ArrivalPredictor
from forecasting.inference.demand_predictor import DemandPredictor
from forecasting.models.anomaly_model import AnomalyModel
from forecasting.models.arrival_model import ArrivalModel
from forecasting.models.demand_model import DemandModel


def test_demand_predictor_returns_python_floats() -> None:
    rng = np.random.default_rng(42)

    model = DemandModel().fit(
        rng.normal(size=(50, 3)),
        np.ones(50),
    )

    predictor = DemandPredictor(model)

    result = predictor.predict(
        rng.normal(size=(2, 3)),
    )

    assert len(result) == 2
    assert all(isinstance(value, float) for value in result)


def test_arrival_predictor_returns_values() -> None:
    rng = np.random.default_rng(42)

    model = ArrivalModel().fit(
        rng.normal(size=(50, 3)),
        np.ones(50) * 20,
    )

    predictor = ArrivalPredictor(model)

    result = predictor.predict_minutes(
        rng.normal(size=(2, 3)),
    )

    assert len(result) == 2
    assert all(value >= 0 for value in result)


def test_anomaly_detector_classifies_severity() -> None:
    rng = np.random.default_rng(42)

    model = AnomalyModel().fit(
        rng.normal(size=(100, 3)),
    )

    detector = AnomalyDetector(model)

    anomalies, scores = detector.detect(
        rng.normal(size=(2, 3)),
    )

    assert len(anomalies) == 2
    assert len(scores) == 2
    assert detector.severity(0.8) == "HIGH"
    assert detector.severity(0.5) == "MEDIUM"
    assert detector.severity(0.2) == "LOW"