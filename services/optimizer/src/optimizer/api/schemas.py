from __future__ import annotations

from pydantic import BaseModel, Field, field_validator


class VehicleInput(BaseModel):
    vehicle_id: str = Field(min_length=1, max_length=100)
    current_soc_percent: float = Field(ge=0, le=100)
    target_soc_percent: float = Field(ge=0, le=100)
    battery_capacity_kwh: float = Field(gt=0)
    departure_minute: int = Field(ge=0)
    required_energy_kwh: float = Field(ge=0)

    @field_validator("target_soc_percent")
    @classmethod
    def target_must_not_be_below_current(cls, value: float, info):
        current = info.data.get("current_soc_percent")
        if current is not None and value < current:
            raise ValueError("target SOC cannot be below current SOC")
        return value


class StationInput(BaseModel):
    station_id: str = Field(min_length=1, max_length=100)
    available_power_kw: float = Field(gt=0)
    connector_count: int = Field(gt=0)


class OptimizationRequest(BaseModel):
    tenant_id: str
    vehicles: list[VehicleInput] = Field(default_factory=list)
    stations: list[StationInput] = Field(default_factory=list)
    grid_limit_kw: float = Field(gt=0)
    energy_price_per_kwh: float = Field(ge=0)
    horizon_minutes: int = Field(gt=0, le=24 * 60)

    @field_validator("tenant_id")
    @classmethod
    def tenant_id_not_blank(cls, value: str) -> str:
        if not value.strip():
            raise ValueError("tenant_id must not be blank")
        return value


class OptimizationResponse(BaseModel):
    optimization_id: str
    feasible: bool
    schedule_kw: list[float]
    objective_value: float
    violations: list[str] = Field(default_factory=list)