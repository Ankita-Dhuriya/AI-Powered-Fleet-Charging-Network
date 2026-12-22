from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime


@dataclass(frozen=True, slots=True)
class GridConstraint:
    constraint_id: str
    maximum_power_kw: float
    valid_from: datetime
    valid_to: datetime

    def __post_init__(self) -> None:
        if not self.constraint_id.strip():
            raise ValueError("constraint_id must not be blank")
        if self.maximum_power_kw <= 0:
            raise ValueError("maximum grid power must be positive")
        if self.valid_to <= self.valid_from:
            raise ValueError("grid constraint end must be after start")