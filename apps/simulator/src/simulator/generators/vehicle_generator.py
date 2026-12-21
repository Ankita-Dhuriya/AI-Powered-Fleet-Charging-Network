"""Electric vehicle generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Vehicle:
    id: uuid.UUID
    tenant_id: uuid.UUID
    fleet_id: uuid.UUID
    battery_capacity_kwh: float
    soc_percent: float
    max_charge_power_kw: float
    odometer_km: float


class VehicleGenerator:
    """Generate EV state suitable for charging simulations."""

    BATTERY_CAPACITIES = (60.0, 75.0, 100.0, 120.0, 150.0)
    CHARGE_POWERS = (60.0, 120.0, 180.0, 240.0, 350.0)

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        fleets: list[tuple[uuid.UUID, uuid.UUID]],
        count: int,
    ) -> list[Vehicle]:
        if not fleets or count < 1:
            raise ValueError("Valid fleets and count are required.")

        result: list[Vehicle] = []

        for index in range(count):
            tenant_id, fleet_id = fleets[index % len(fleets)]
            battery = self._rng.choice(self.BATTERY_CAPACITIES)

            result.append(
                Vehicle(
                    id=uuid.UUID(int=self._rng.getrandbits(128)),
                    tenant_id=tenant_id,
                    fleet_id=fleet_id,
                    battery_capacity_kwh=battery,
                    soc_percent=round(self._rng.uniform(15.0, 90.0), 2),
                    max_charge_power_kw=min(
                        self._rng.choice(self.CHARGE_POWERS),
                        battery * 2,
                    ),
                    odometer_km=round(
                        self._rng.uniform(5_000, 250_000),
                        1,
                    ),
                )
            )

        return result
        