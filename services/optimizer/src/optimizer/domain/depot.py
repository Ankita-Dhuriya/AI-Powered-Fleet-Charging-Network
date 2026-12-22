from __future__ import annotations

from dataclasses import dataclass, field

from optimizer.domain.station import Station
from optimizer.domain.vehicle import Vehicle


@dataclass(frozen=True, slots=True)
class Depot:
    depot_id: str
    vehicles: tuple[Vehicle, ...] = field(default_factory=tuple)
    stations: tuple[Station, ...] = field(default_factory=tuple)
    grid_limit_kw: float = 0.0

    def __post_init__(self) -> None:
        if not self.depot_id.strip():
            raise ValueError("depot_id must not be blank")
        if self.grid_limit_kw <= 0:
            raise ValueError("grid limit must be positive")