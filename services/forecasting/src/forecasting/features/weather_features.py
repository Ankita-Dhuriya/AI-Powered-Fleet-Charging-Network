from __future__ import annotations

import numpy as np
import pandas as pd


def build_weather_features(
    temperature_c: list[float] | None = None,
    precipitation_mm: list[float] | None = None,
) -> pd.DataFrame:
    """Normalize optional weather signals into model-ready features."""
    temperature = np.asarray(
        temperature_c or [],
        dtype=float,
    )
    precipitation = np.asarray(
        precipitation_mm or [],
        dtype=float,
    )

    size = max(len(temperature), len(precipitation))

    if size == 0:
        return pd.DataFrame(
            columns=[
                "temperature_c",
                "precipitation_mm",
                "is_raining",
            ]
        )

    temperature = np.resize(temperature, size)
    precipitation = np.resize(precipitation, size)

    return pd.DataFrame(
        {
            "temperature_c": temperature,
            "precipitation_mm": np.maximum(precipitation, 0),
            "is_raining": (precipitation > 0).astype(int),
        }
    )