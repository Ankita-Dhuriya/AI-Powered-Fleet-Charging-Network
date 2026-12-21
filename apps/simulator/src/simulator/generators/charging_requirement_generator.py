"""Charging requirement generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(frozen=True, slots=True)
class ChargingRequirement:
    id: uuid.UUID
    tenant_id: uuid.UUID
    vehicle_id: uuid.UUID
    requested_energy_kwh: float
    minimum_soc_percent: float
    target_soc_percent: float
    earliest_start: datetime
    latest_end: datetime
    priority: int
    max_power_kw: float


class CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63:
    """Generate deadline-aware charging requirements."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        vehicles: list[tuple[uuid.UUID, uuid.UUID]],
        now: datetime | None = None,
    ) -> list[ChargingRequirement]:
        if not vehicles:
            return []

        now = now or datetime.now(timezone.utc)
        result: list[ChargingRequirement] = []

        for tenant_id, vehicle_id in vehicles:
            target_soc = self._rng.uniform(70.0, 100.0)
            minimum_soc = self._rng.uniform(15.0, 35.0)
            earliest = now + timedelta(
                minutes=self._rng.randint(0, 30)
            )
            latest = earliest + timedelta(
                minutes=self._rng.randint(60, 360)
            )

            result.append(
                ChargingRequirement(
                    id=uuid.UUID(int=self._rng.getrandbits(128)),
                    tenant_id=tenant_id,
                    vehicle_id=vehicle_id,
                    requested_energy_kwh=round(
                        self._rng.uniform(10.0, 100.0),
                        2,
                    ),
                    minimum_soc_percent=round(minimum_soc, 2),
                    target_soc_percent=round(
                        max(target_soc, minimum_soc),
                        2,
                    ),
                    earliest_start=earliest,
                    latest_end=latest,
                    priority=self._rng.randint(1, 10),
                    max_power_kw=self._rng.choice(
                        [60.0, 120.0, 180.0, 240.0]
                    ),
                )
            )

        return result