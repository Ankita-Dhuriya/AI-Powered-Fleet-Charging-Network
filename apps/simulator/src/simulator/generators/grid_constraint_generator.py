"""Grid constraint generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(frozen=True, slots=True)
class GridConstraint:
    id: uuid.UUID
    tenant_id: uuid.UUID
    depot_id: uuid.UUID
    valid_from: datetime
    valid_to: datetime
    max_import_kw: float
    max_export_kw: float
    emergency: bool


class GridConstraintGenerator:
    """Generate grid operating constraints."""

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        depots: list[tuple[uuid.UUID, uuid.UUID]],
        start: datetime | None = None,
        intervals: int = 24,
    ) -> list[GridConstraint]:
        if not depots:
            return []

        start = start or datetime.now(timezone.utc)
        result: list[GridConstraint] = []

        for tenant_id, depot_id in depots:
            for index in range(intervals):
                valid_from = start + timedelta(hours=index)
                emergency = self._rng.random() < 0.05

                result.append(
                    GridConstraint(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        tenant_id=tenant_id,
                        depot_id=depot_id,
                        valid_from=valid_from,
                        valid_to=valid_from + timedelta(hours=1),
                        max_import_kw=(
                            self._rng.choice(
                                [250.0, 500.0, 750.0, 1000.0]
                            )
                            * (0.5 if emergency else 1.0)
                        ),
                        max_export_kw=self._rng.choice(
                            [0.0, 25.0, 50.0]
                        ),
                        emergency=emergency,
                    )
                )

        return result