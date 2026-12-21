"""Validated simulator scenario configuration models."""

from __future__ import annotations

from datetime import datetime
from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator


TrafficMode = Literal["normal", "peak", "burst", "failure"]


class LoadProfile(BaseModel):
    """Traffic generation profile."""

    model_config = ConfigDict(extra="forbid")

    requests_per_second: float = Field(
        default=1.0,
        ge=0,
        le=1_000_000,
    )
    telemetry_events_per_second: float = Field(
        default=1.0,
        ge=0,
        le=1_000_000,
    )
    vehicles: int = Field(
        default=100,
        ge=1,
        le=10_000_000,
    )


class ScenarioDuration(BaseModel):
    """Optional scenario time boundaries."""

    model_config = ConfigDict(extra="forbid")

    duration_seconds: int = Field(
        default=300,
        ge=1,
        le=86_400,
    )
    start_at: datetime | None = None
    end_at: datetime | None = None

    @model_validator(mode="after")
    def validate_time_range(self) -> "ScenarioDuration":
        if self.start_at and self.end_at:
            if self.end_at <= self.start_at:
                raise ValueError(
                    "end_at must be after start_at"
                )

            duration = (
                self.end_at - self.start_at
            ).total_seconds()

            if duration > 86_400:
                raise ValueError(
                    "Scenario duration cannot exceed 24 hours."
                )

        return self


class FailureDefinition(BaseModel):
    """Failure injection configuration."""

    model_config = ConfigDict(extra="forbid")

    component: str = Field(min_length=1, max_length=128)
    failure_mode: str = Field(min_length=1, max_length=128)
    duration_seconds: int = Field(
        default=60,
        ge=1,
        le=86_400,
    )
    probability: float = Field(
        default=1.0,
        ge=0,
        le=1,
    )


class ScenarioConfig(BaseModel):
    """Top-level simulator scenario."""

    model_config = ConfigDict(
        extra="forbid",
        str_strip_whitespace=True,
    )

    scenario_id: str = Field(
        min_length=1,
        max_length=128,
        pattern=r"^[a-zA-Z0-9][a-zA-Z0-9._-]*$",
    )
    version: int = Field(
        default=1,
        ge=1,
    )
    category: Literal[
        "NORMAL",
        "PEAK",
        "BURST",
        "EMERGENCY",
        "FAILURE",
    ]
    description: str = Field(
        min_length=1,
        max_length=2_000,
    )
    traffic_mode: TrafficMode | None = None
    duration: ScenarioDuration = Field(
        default_factory=ScenarioDuration,
    )
    load: LoadProfile = Field(
        default_factory=LoadProfile,
    )
    inputs: dict[str, Any] = Field(
        default_factory=dict,
    )
    constraints: dict[str, Any] = Field(
        default_factory=dict,
    )
    objectives: list[str] = Field(
        default_factory=list,
        max_length=50,
    )
    failure: FailureDefinition | None = None

    @model_validator(mode="after")
    def validate_category(self) -> "ScenarioConfig":
        if self.category == "FAILURE" and self.failure is None:
            raise ValueError(
                "Failure scenarios require a failure definition."
            )

        if (
            self.category != "FAILURE"
            and self.failure is not None
        ):
            raise ValueError(
                "Only FAILURE scenarios may define a failure."
            )

        return self