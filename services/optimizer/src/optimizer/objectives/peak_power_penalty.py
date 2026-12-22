from __future__ import annotations

from collections.abc import Sequence


def calculate_peak_power_penalty(
    *,
    power_kw: Sequence[float],
    target_peak_kw: float,
    penalty_per_kw: float,
) -> float:
    """Penalize the amount by which the schedule exceeds the target peak."""
    if target_peak_kw < 0:
        raise ValueError("target_peak_kw cannot be negative")

    if penalty_per_kw < 0:
        raise ValueError("penalty_per_kw cannot be negative")

    if any(power < 0 for power in power_kw):
        raise ValueError("Charging power cannot be negative")

    peak = max(power_kw, default=0.0)
    excess = max(peak - target_peak_kw, 0.0)

    return excess * penalty_per_kw