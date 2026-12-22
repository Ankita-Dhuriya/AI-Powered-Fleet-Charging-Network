from __future__ import annotations

import numpy as np
from fastapi import FastAPI

from forecasting.api.routes import configure_predictors, router
from forecasting.inference.anomaly_detector import AnomalyDetector
from forecasting.inference.arrival_predictor import ArrivalPredictor
from forecasting.inference.demand_predictor import DemandPredictor
from forecasting.models.anomaly_model import AnomalyModel
from forecasting.models.arrival_model import ArrivalModel
from forecasting.models.demand_model import DemandModel

app = FastAPI(
    title="AI Fleet Charging Forecasting Service",
    version="1.0.0",
)

app.include_router(router)


def _bootstrap_models() -> None:
    """
    Bootstrap deterministic baseline models when external artifacts
    are not configured.

    Production deployments should replace these fitted objects with
    immutable registry artifacts.
    """
    rng = np.random.default_rng(42)

    demand = DemandModel().fit(
        rng.normal(0, 1, (100, 8)),
        np.maximum(
            rng.normal(200, 30, 100),
            0,
        ),
    )

    arrival = ArrivalModel().fit(
        rng.normal(0, 1, (100, 4)),
        np.maximum(
            rng.normal(30, 8, 100),
            1,
        ),
    )

    anomaly = AnomalyModel().fit(
        rng.normal(0, 1, (500, 6)),
    )

    configure_predictors(
        DemandPredictor(demand),
        ArrivalPredictor(arrival),
        AnomalyDetector(anomaly),
    )


_bootstrap_models()