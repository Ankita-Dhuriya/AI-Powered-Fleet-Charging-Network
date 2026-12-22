from __future__ import annotations

from datetime import datetime
from typing import Any, Literal

from pydantic import BaseModel, Field


class ForecastRequest(BaseModel):
    tenant_id: str = Field(min_length=1)
    horizon_hours: int = Field(default=24, ge=1, le=168)
    timestamps: list[datetime]
    demand_kw: list[float] = Field(default_factory=list)
    vehicle_count: list[int] = Field(default_factory=list)
    price_per_kwh: list[float] = Field(default_factory=list)


class ForecastResponse(BaseModel):
    model_name: str
    model_version: str
    predictions: list[float]
    generated_at: datetime


class ArrivalRequest(BaseModel):
    tenant_id: str = Field(min_length=1)
    vehicle_id: str = Field(min_length=1)
    current_soc_percent: float = Field(ge=0, le=100)
    distance_to_depot_km: float = Field(ge=0)
    historical_arrivals: list[float] = Field(default_factory=list)


class ArrivalResponse(BaseModel):
    probability: float = Field(ge=0, le=1)
    predicted_minutes: float = Field(ge=0)
    model_version: str


class AnomalyRequest(BaseModel):
    tenant_id: str = Field(min_length=1)
    vehicle_id: str = Field(min_length=1)
    features: dict[str, float]


class AnomalyResponse(BaseModel):
    anomaly: bool
    score: float
    severity: Literal["LOW", "MEDIUM", "HIGH"]
    model_version: str


class HealthResponse(BaseModel):
    status: str
    models: dict[str, str]