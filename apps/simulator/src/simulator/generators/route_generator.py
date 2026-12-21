"""Vehicle route generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class RoutePoint:
    latitude: float
    longitude: float
    sequence: int


@dataclass(frozen=True, slots=True)
class VehicleRoute:
    id: uuid.UUID
    tenant_id: uuid.UUID
    vehicle_id: uuid.UUID
    points: tuple[RoutePoint, ...]
    distance_km: float


class RouteGenerator:
    """Generate bounded synthetic routes."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        vehicles: list[tuple[uuid.UUID, uuid.UUID]],
        points_per_route: int = 8,
    ) -> list[VehicleRoute]:
        if points_per_route < 2:
            raise ValueError(
                "A route requires at least two points."
            )

        routes: list[VehicleRoute] = []

        for tenant_id, vehicle_id in vehicles:
            latitude = self._rng.uniform(18.45, 18.65)
            longitude = self._rng.uniform(73.70, 73.95)
            points: list[RoutePoint] = []

            for sequence in range(points_per_route):
                latitude += self._rng.uniform(-0.01, 0.01)
                longitude += self._rng.uniform(-0.01, 0.01)

                points.append(
                    RoutePoint(
                        latitude=round(latitude, 6),
                        longitude=round(longitude, 6),
                        sequence=sequence,
                    )
                )

            routes.append(
                VehicleRoute(
                    id=uuid.UUID(int=self._rng.getrandbits(128)),
                    tenant_id=tenant_id,
                    vehicle_id=vehicle_id,
                    points=tuple(points),
                    distance_km=round(
                        self._rng.uniform(5.0, 150.0),
                        2,
                    ),
                )
            )

        return routes