from __future__ import annotations

import numpy as np
import pandas as pd


def build_temporal_features(timestamps: list[pd.Timestamp]) -> pd.DataFrame:
    """Build deterministic calendar and cyclical time features."""
    values = pd.DatetimeIndex(timestamps)

    hour = values.hour.to_numpy()
    weekday = values.dayofweek.to_numpy()

    return pd.DataFrame(
        {
            "hour": hour,
            "day_of_week": weekday,
            "is_weekend": (weekday >= 5).astype(int),
            "sin_hour": np.sin(2 * np.pi * hour / 24),
            "cos_hour": np.cos(2 * np.pi * hour / 24),
            "sin_weekday": np.sin(2 * np.pi * weekday / 7),
            "cos_weekday": np.cos(2 * np.pi * weekday / 7),
        }
    )