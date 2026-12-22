from __future__ import annotations

from datetime import datetime, timezone

import numpy as np
import pandas as pd
from fastapi import APIRouter, HTTPException

from forecasting.api.schemas import (
    AnomalyRequest,
    AnomalyResponse,
    ArrivalRequest,
    ArrivalResponse,
    ForecastRequest,
    ForecastResponse,
    HealthResponse,
)
from forecasting.features.feature_pipeline import (
    build_forecasting_features,
)
from forecasting.inference.anomaly_detector import AnomalyDetector
from forecasting.inference.arrival_predictor import ArrivalPredictor
from forecasting.inference.demand_predictor import DemandPredictor

router = APIRouter(prefix="/api/v1")

_demand_predictor: DemandPredictor | None = None
_arrival_predictor: ArrivalPredictor | None = None
_anomaly_detector: AnomalyDetector | None = None


def configure_predictors(
    demand: DemandPredictor,
    arrival: ArrivalPredictor,
    anomaly: AnomalyDetector,
) -> None:
    global _demand_predictor
    global _arrival_predictor
    global _anomaly_detector

    _demand_predictor = demand
    _arrival_predictor = arrival
    _anomaly_detector = anomaly


@router.get("/health", response_model=HealthResponse)
def health() -> HealthResponse:
    return HealthResponse(
        status="UP",
        models={
            "demand": (
                _demand_predictor.model.version
                if _demand_predictor
                else "unavailable"
            ),
            "arrival": (
                _arrival_predictor.model.version
                if _arrival_predictor
                else "unavailable"
            ),
            "anomaly": (
                _anomaly_detector.model.version
                if _anomaly_detector
                else "unavailable"
            ),
        },
    )


@router.post("/forecasts/demand", response_model=ForecastResponse)
def forecast_demand(
    request: ForecastRequest,
) -> ForecastResponse:
    if _demand_predictor is None:
        raise HTTPException(
            status_code=503,
            detail="Demand model is unavailable.",
        )

    if not request.timestamps:
        raise HTTPException(
            status_code=400,
            detail="At least one timestamp is required.",
        )

    features = build_forecasting_features(
        timestamps=[
            pd.Timestamp(value)
            for value in request.timestamps
        ],
        vehicle_count=request.vehicle_count,
        demand_kw=request.demand_kw,
        price_per_kwh=request.price_per_kwh,
    )

    matrix = features.to_numpy(dtype=float)

    predictions = _demand_predictor.predict(
        matrix,
    )

    return ForecastResponse(
        model_name="demand",
        model_version=_demand_predictor.model.version,
        predictions=predictions[:request.horizon_hours],
        generated_at=datetime.now(timezone.utc),
    )


@router.post("/forecasts/arrival", response_model=ArrivalResponse)
def forecast_arrival(
    request: ArrivalRequest,
) -> ArrivalResponse:
    if _arrival_predictor is None:
        raise HTTPException(
            status_code=503,
            detail="Arrival model is unavailable.",
        )

    historical = request.historical_arrivals or [30.0]

    features = np.array(
        [
            [
                request.current_soc_percent,
                request.distance_to_depot_km,
                float(np.mean(historical)),
                float(np.std(historical)),
            ]
        ],
        dtype=float,
    )

    minutes = _arrival_predictor.predict_minutes(
        features,
    )[0]

    probability = max(
        0.0,
        min(
            1.0,
            1.0 - request.distance_to_depot_km / 500.0,
        ),
    )

    return ArrivalResponse(
        probability=round(probability, 4),
        predicted_minutes=minutes,
        model_version=_arrival_predictor.model.version,
    )


@router.post("/forecasts/anomaly", response_model=AnomalyResponse)
def detect_anomaly(
    request: AnomalyRequest,
) -> AnomalyResponse:
    if _anomaly_detector is None:
        raise HTTPException(
            status_code=503,
            detail="Anomaly model is unavailable.",
        )

    values = list(request.features.values())

    if not values:
        raise HTTPException(
            status_code=400,
            detail="At least one feature is required.",
        )

    matrix = np.asarray(
        [values],
        dtype=float,
    )

    anomalies, scores = _anomaly_detector.detect(
        matrix,
    )

    score = scores[0]

    return AnomalyResponse(
        anomaly=anomalies[0],
        score=score,
        severity=_anomaly_detector.severity(score),
        model_version=_anomaly_detector.model.version,
    )