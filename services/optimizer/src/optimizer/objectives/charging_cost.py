from __future__ import annotations

from collections.abc import Sequence


def calculate_charging_cost(
    *,
    power_kw: Sequence[float],
    price_per_kwh: Sequence[float] | float,
    interval_hours: float = 0.25,
) -> float:
    """Calculate the energy cost represented by a charging power schedule."""
    if interval_hours <= 0:
        raise ValueError("interval_hours must be positive")

    if any(power < 0 for power in power_kw):
        raise ValueError("Charging power cannot be negative")

    if isinstance(price_per_kwh, (int, float)):
        prices = [float(price_per_kwh)] * len(power_kw)
    else:
        prices = [float(price) for price in price_per_kwh]

        if len(prices) != len(power_kw):
            raise ValueError(
                "price_per_kwh must contain one value per charging interval"
            )

    if any(price < 0 for price in prices):
        raise ValueError("Electricity price cannot be negative")

    return sum(
        power * interval_hours * price
        for power, price in zip(power_kw, prices, strict=True)
    )