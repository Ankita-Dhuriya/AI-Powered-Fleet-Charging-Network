"""Tenant entity generation."""

from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Tenant:
    """Simulated tenant."""

    id: uuid.UUID
    name: str


class TenantGenerator:
    """Generate deterministic tenant identities."""

    def __init__(
        self,
        rng: random.Random,
        prefix: str = "tenant",
    ) -> None:
        self._rng = rng
        self._prefix = prefix

    def generate(self, count: int) -> list[Tenant]:
        if count < 1:
            raise ValueError("count must be positive")

        return [
            Tenant(
                id=uuid.UUID(int=self._rng.getrandbits(128)),
                name=f"{self._prefix}-{index:05d}",
            )
            for index in range(1, count + 1)
        ]