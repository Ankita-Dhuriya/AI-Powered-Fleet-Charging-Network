from __future__ import annotations


def calculate_deadline_penalty(
    *,
    required_energy_kwh: float,
    delivered_energy_kwh: float,
    penalty_per_kwh: float,
) -> float:
    """Apply a linear penalty to energy that remains unmet at the deadline."""
    if required_energy_kwh < 0:
        raise ValueError("required_energy_kwh cannot be negative")

    if delivered_energy_kwh < 0:
        raise ValueError("delivered_energy_kwh cannot be negative")

    if penalty_per_kwh < 0:
        raise ValueError("penalty_per_kwh cannot be negative")

    unmet_energy = max(required_energy_kwh - delivered_energy_kwh, 0.0)

    return unmet_energy * penalty_per_kwh