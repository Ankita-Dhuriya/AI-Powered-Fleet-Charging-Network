"""Charging-session generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(frozen=True, slots=True)
class ChargingSession:
    id: uuid.UUID
    tenant_id: uuid.UUID
    vehicle_id: uuid.UUID
    station_id: uuid.UUID
    connector_id: uuid.UUID
    started_at: datetime
    target_energy_kwh: float
    delivered_energy_kwh: float
    target_soc_percent: float
    status: str


class ChargingSessionGenerator:
    """Generate charging sessions for connected vehicles."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        assignments: list[
            tuple[uuid.UUID, uuid.UUID, uuid.UUID, uuid.UUID]
        ],
        now: datetime | None = None,
    ) -> list[ChargingSession]:
        now = now or datetime.now(timezone.utc)
        result: list[ChargingSession] = []

        for tenant_id, vehicle_id, station_id, connector_id in assignments:
            started = now - timedelta(
                minutes=self._rng.randint(0, 45)
            )
            target = round(self._rng.uniform(20.0, 120.0), 2)
            delivered = round(
                self._rng.uniform(0.0, target * 0.8),
                2,
            )

            result.append(
                ChargingSession(
                    id=uuid.UUID(int=self._rng.getrandbits(128)),
                    tenant_id=tenant_id,
                    vehicle_id=vehicle_id,
                    station_id=station_id,
                    connector_id=connector_id,
                    started_at=started,
                    target_energy_kwh=target,
                    delivered_energy_kwh=delivered,
                    target_soc_percent=round(
                        self._rng.uniform(80.0, 100.0),
                        2,
                    ),
                    status="CHARGING",
                )
            )

        return result