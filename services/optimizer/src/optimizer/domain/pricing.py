from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from decimal import Decimal


@dataclass(frozen=True, slots=True)
class ElectricityPrice:
    effective_from: datetime
    effective_to: datetime
    price_per_kwh: Decimal
    currency: str = "INR"

    def __post_init__(self) -> None:
        if self.effective_to <= self.effective_from:
            raise ValueError("pricing interval must be positive")
        if self.price_per_kwh < 0:
            raise ValueError("electricity price cannot be negative")
        if len(self.currency) != 3:
            raise ValueError("currency must be an ISO-4217 code")