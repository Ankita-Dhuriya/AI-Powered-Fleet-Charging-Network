"""Depot generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Depot:
    id: uuid.UUID
    tenant_id: uuid.UUID
    name: str
    latitude: float
    longitude: float
    capacity_kw: float


class DepotGenerator:
    """Generate realistic depot locations and capacities."""

    def __init__(
        self,
        rng: random.Random,
        latitude_range: tuple[float, float] = (18.45, 18.65),
        longitude_range: tuple[float, float] = (73.70, 73.95),
    ) -> None:
        self._rng = rng
        self._lat_range = latitude_range
        self._lon_range = longitude_range

    def generate(
        self,
        tenants: list[uuid.UUID],
        depots_per_tenant: int = 2,
    ) -> list[Depot]:
        if not tenants or depots_per_tenant < 1:
            raise ValueError("Invalid depot generation parameters.")

        result: list[Depot] = []

        for tenant_id in tenants:
            for index in range(depots_per_tenant):
                result.append(
                    Depot(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        tenant_id=tenant_id,
                        name=f"Depot-{str(tenant_id)[:8]}-{index + 1}",
                        latitude=self._rng.uniform(*self._lat_range),
                        longitude=self._rng.uniform(*self._lon_range),
                        capacity_kw=self._rng.choice(
                            [250.0, 500.0, 750.0, 1000.0, 1500.0]
                        ),
                    )
                )

        return result