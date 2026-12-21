"""Charging-station failure injection."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass, field


@dataclass(slots=True)
class StationFailure:
    """Track stations that are currently unavailable."""

    rng: random.Random
    unavailable_stations: set[uuid.UUID] = field(
        default_factory=set
    )

    def fail(self, station_id: uuid.UUID) -> None:
        self.unavailable_stations.add(station_id)

    def recover(self, station_id: uuid.UUID) -> None:
        self.unavailable_stations.discard(station_id)

    def is_failed(self, station_id: uuid.UUID) -> bool:
        return station_id in self.unavailable_stations

    def select_random(
        self,
        station_ids: list[uuid.UUID],
        count: int = 1,
    ) -> list[uuid.UUID]:
        if count < 1:
            raise ValueError("count must be positive.")

        candidates = [
            station_id
            for station_id in station_ids
            if station_id not in self.unavailable_stations
        ]

        if not candidates:
            return []

        selected = self.rng.sample(
            candidates,
            min(count, len(candidates)),
        )

        self.unavailable_stations.update(selected)
        return selected