from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Station:
    station_id: str
    available_power_kw: float
    connector_count: int

    def __post_init__(self) -> None:
        if not self.station_id.strip():
            raise ValueError("station_id must not be blank")
        if self.available_power_kw <= 0:
            raise ValueError("available power must be positive")
        if self.connector_count <= 0:
            raise ValueError("connector count must be positive")