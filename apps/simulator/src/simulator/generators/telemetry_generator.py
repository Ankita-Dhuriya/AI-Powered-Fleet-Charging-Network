"""Vehicle telemetry generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from datetime import datetime, timezone


@dataclass(frozen=True, slots=True)
class VehicleTelemetry:
    vehicle_id: uuid.UUID
    tenant_id: uuid.UUID
    timestamp: datetime
    latitude: float
    longitude: float
    speed_kph: float
    soc_percent: float
    battery_temperature_c: float
    odometer_km: float


class TelemetryGenerator:
    """Generate physically bounded vehicle telemetry."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        vehicles: list[tuple[uuid.UUID, uuid.UUID]],
        now: datetime | None = None,
    ) -> list[VehicleTelemetry]:
        now = now or datetime.now(timezone.utc)

        return [
            VehicleTelemetry(
                vehicle_id=vehicle_id,
                tenant_id=tenant_id,
                timestamp=now,
                latitude=round(
                    self._rng.uniform(18.45, 18.65),
                    6,
                ),
                longitude=round(
                    self._rng.uniform(73.70, 73.95),
                    6,
                ),
                speed_kph=round(
                    self._rng.uniform(0.0, 90.0),
                    2,
                ),
                soc_percent=round(
                    self._rng.uniform(10.0, 100.0),
                    2,
                ),
                battery_temperature_c=round(
                    self._rng.uniform(20.0, 48.0),
                    2,
                ),
                odometer_km=round(
                    self._rng.uniform(5_000.0, 250_000.0),
                    1,
                ),
            )
            for tenant_id, vehicle_id in vehicles
        ]