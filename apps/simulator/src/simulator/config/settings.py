"""Runtime settings for the fleet charging simulator."""

from __future__ import annotations

from functools import lru_cache
from typing import Literal

from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class SimulatorSettings(BaseSettings):
    """Environment-driven simulator configuration."""

    model_config = SettingsConfigDict(
        env_prefix="SIMULATOR_",
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=False,
        extra="ignore",
    )

    environment: Literal[
        "dev",
        "test",
        "staging",
        "production",
    ] = "dev"

    traffic_mode: Literal[
        "normal",
        "peak",
        "burst",
        "failure",
    ] = "normal"

    duration_seconds: int = Field(
        default=300,
        ge=1,
        le=86_400,
    )

    random_seed: int = Field(
        default=42,
        ge=0,
        le=2**63 - 1,
    )

    log_level: Literal[
        "DEBUG",
        "INFO",
        "WARNING",
        "ERROR",
        "CRITICAL",
    ] = "INFO"

    gateway_base_url: str = "http://localhost:8080"

    kafka_bootstrap_servers: str = "localhost:9092"

    kafka_client_id: str = "fleet-simulator"

    kafka_topic_prefix: str = "aifleet"

    tenant_count: int = Field(
        default=10,
        ge=1,
        le=100_000,
    )

    vehicle_count: int = Field(
        default=1_000,
        ge=1,
        le=10_000_000,
    )

    station_count: int = Field(
        default=100,
        ge=1,
        le=1_000_000,
    )

    telemetry_interval_seconds: float = Field(
        default=10.0,
        gt=0,
        le=3_600,
    )

    request_timeout_seconds: float = Field(
        default=10.0,
        gt=0,
        le=300,
    )

    max_concurrency: int = Field(
        default=100,
        ge=1,
        le=10_000,
    )

    @field_validator(
        "gateway_base_url",
        "kafka_bootstrap_servers",
    )
    @classmethod
    def reject_blank(cls, value: str) -> str:
        value = value.strip()

        if not value:
            raise ValueError("Configuration value cannot be blank.")

        return value


@lru_cache(maxsize=1)
def get_settings() -> SimulatorSettings:
    """Return the process-wide immutable settings instance."""
    return SimulatorSettings()