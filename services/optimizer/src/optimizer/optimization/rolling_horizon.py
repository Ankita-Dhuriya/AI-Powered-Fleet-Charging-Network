from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class RollingHorizonConfig:
    horizon_minutes: int
    step_minutes: int

    def __post_init__(self) -> None:
        if self.horizon_minutes <= 0:
            raise ValueError("horizon_minutes must be positive")

        if self.step_minutes <= 0:
            raise ValueError("step_minutes must be positive")

        if self.step_minutes > self.horizon_minutes:
            raise ValueError(
                "step_minutes cannot exceed horizon_minutes"
            )


@dataclass(frozen=True, slots=True)
class HorizonWindow:
    start_minute: int
    end_minute: int


class RollingHorizonOptimizer:
    """Generates deterministic optimization windows."""

    def __init__(self, config: RollingHorizonConfig) -> None:
        self._config = config

    def windows(
        self,
        *,
        start_minute: int,
        end_minute: int,
    ) -> list[HorizonWindow]:
        if start_minute < 0:
            raise ValueError("start_minute cannot be negative")

        if end_minute <= start_minute:
            raise ValueError("end_minute must be after start_minute")

        result: list[HorizonWindow] = []
        cursor = start_minute

        while cursor < end_minute:
            window_end = min(
                cursor + self._config.horizon_minutes,
                end_minute,
            )

            result.append(
                HorizonWindow(
                    start_minute=cursor,
                    end_minute=window_end,
                )
            )

            if window_end == end_minute:
                break

            cursor += self._config.step_minutes

        return result