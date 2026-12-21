"""Charging connector generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass
from typing import Literal


ConnectorType = Literal["CCS2", "CHADEMO", "TYPE2", "NACS"]


@dataclass(frozen=True, slots=True)
class Connector:
    id: uuid.UUID
    station_id: uuid.UUID
    tenant_id: uuid.UUID
    connector_type: ConnectorType
    max_power_kw: float
    status: str


class ConnectorGenerator:
    """Generate connectors for stations."""

    CONNECTOR_TYPES: tuple[tuple[ConnectorType, float], ...] = (
        ("CCS2", 350.0),
        ("CHADEMO", 150.0),
        ("TYPE2", 22.0),
        ("NACS", 250.0),
    )

    def __init__(self, rng: random.Random) -> None:
        self._rng = rng

    def generate(
        self,
        stations: list[tuple[uuid.UUID, uuid.UUID, int]],
    ) -> list[Connector]:
        result: list[Connector] = []

        for tenant_id, station_id, connector_count in stations:
            for _ in range(connector_count):
                connector_type, power = self._rng.choice(
                    self.CONNECTOR_TYPES
                )

                result.append(
                    Connector(
                        id=uuid.UUID(int=self._rng.getrandbits(128)),
                        station_id=station_id,
                        tenant_id=tenant_id,
                        connector_type=connector_type,
                        max_power_kw=power,
                        status="AVAILABLE",
                    )
                )

        return result