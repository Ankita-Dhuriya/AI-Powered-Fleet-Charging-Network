from __future__ import annotations

import numpy as np
import pandas as pd


def build_pricing_features(
    price_per_kwh: list[float],
) -> pd.DataFrame:
    """Build current, delta, and rolling pricing features."""
    prices = np.asarray(price_per_kwh, dtype=float)

    if prices.size == 0:
        return pd.DataFrame(
            columns=[
                "price_per_kwh",
                "price_delta",
                "price_rolling_mean",
            ]
        )

    series = pd.Series(prices)

    return pd.DataFrame(
        {
            "price_per_kwh": prices,
            "price_delta": series.diff().fillna(0).to_numpy(),
            "price_rolling_mean": (
                series.rolling(3, min_periods=1).mean().to_numpy()
            ),
        }
    )