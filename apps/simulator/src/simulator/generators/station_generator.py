"""Charging station generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Station:
    id: uuid.UUID
    tenant_id: uuid.UUID
    depot_id: uuid.UUID
    name: str
    latitude: float
    longitude: float
    connector_count: int


class StationGenerator:
    """Generate charging stations attached to depots."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        depots: list[tuple[uuid.UUID, uuid.UUID]],
        stations_per_depot: int = 4,
    ) -> list[Station]:
        if not depots or stations_per_depot < 1:
            raise ValueError("Invalid station generation parameters.")

        result: list[Station] = []

        for tenant_id, depot_id in depots:
            for index in range(stations_per_depot):
                result.append(
                    Station(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        tenant_id=tenant_id,
                        depot_id=depot_id,
                        name=f"Station-{str(depot_id)[:8]}-{index + 1}",
                        latitude=round(
                            self._rng.uniform(18.45, 18.65),
                            6,
                        ),
                        longitude=round(
                            self._rng.uniform(73.70, 73.95),
                            6,
                        ),
                        connector_count=self._rng.choice(
                            [2, 4, 6, 8, 12]
                        ),
                    )
                )

        return result