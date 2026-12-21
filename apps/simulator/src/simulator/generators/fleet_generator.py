"""Fleet entity generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Fleet:
    id: uuid.UUID
    tenant_id: uuid.UUID
    name: str
    vehicle_count: int


class FleetGenerator:
    """Generate fleets for existing tenants."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        tenants: list[uuid.UUID],
        fleets_per_tenant: int = 2,
        vehicles_per_fleet: int = 25,
    ) -> list[Fleet]:
        if not tenants:
            raise ValueError("At least one tenant is required.")
        if fleets_per_tenant < 1 or vehicles_per_fleet < 1:
            raise ValueError("Fleet counts must be positive.")

        result: list[Fleet] = []

        for tenant_id in tenants:
            for index in range(fleets_per_tenant):
                result.append(
                    Fleet(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        tenant_id=tenant_id,
                        name=f"Fleet-{str(tenant_id)[:8]}-{index + 1}",
                        vehicle_count=vehicles_per_fleet,
                    )
                )

        return result