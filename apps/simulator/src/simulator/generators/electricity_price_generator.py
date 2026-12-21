"""Electricity price generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(frozen=True, slots=True)
class ElectricityPrice:
    id: uuid.UUID
    tenant_id: uuid.UUID
    valid_from: datetime
    valid_to: datetime
    price_per_kwh: float
    currency: str


class ElectricityPriceGenerator:
    """Generate time-bounded electricity prices."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        tenants: list[uuid.UUID],
        start: datetime | None = None,
        intervals: int = 24,
    ) -> list[ElectricityPrice]:
        if intervals < 1 or intervals > 168:
            raise ValueError("intervals must be between 1 and 168.")

        start = start or datetime.now(timezone.utc)
        result: list[ElectricityPrice] = []

        for tenant_id in tenants:
            for index in range(intervals):
                valid_from = start + timedelta(hours=index)

                result.append(
                    ElectricityPrice(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        tenant_id=tenant_id,
                        valid_from=valid_from,
                        valid_to=valid_from + timedelta(hours=1),
                        price_per_kwh=round(
                            self._rng.uniform(5.0, 25.0),
                            4,
                        ),
                        currency="INR",
                    )
                )

        return result