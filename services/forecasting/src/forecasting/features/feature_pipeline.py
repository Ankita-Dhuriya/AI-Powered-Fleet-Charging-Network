from __future__ import annotations

import pandas as pd

from forecasting.features.fleet_features import build_fleet_features
from forecasting.features.pricing_features import build_pricing_features
from forecasting.features.temporal_features import build_temporal_features
from forecasting.features.weather_features import build_weather_features


def build_forecasting_features(
    timestamps: list[pd.Timestamp],
    vehicle_count: list[int],
    demand_kw: list[float],
    price_per_kwh: list[float],
) -> pd.DataFrame:
    """Combine independently testable feature builders."""
    temporal = build_temporal_features(timestamps)
    fleet = build_fleet_features(
        vehicle_count,
        demand_kw,
    )
    pricing = build_pricing_features(price_per_kwh)

    frames = [
        frame.reset_index(drop=True)
        for frame in (temporal, fleet, pricing)
    ]

    size = max(
        [len(frame) for frame in frames],
        default=0,
    )

    normalized: list[pd.DataFrame] = []

    for frame in frames:
        if len(frame) == size:
            normalized.append(frame)
        elif len(frame) == 0:
            normalized.append(
                pd.DataFrame(
                    {
                        column: [0.0] * size
                        for column in frame.columns
                    }
                )
            )
        else:
            normalized.append(
                frame.reindex(
                    range(size),
                    fill_value=0,
                )
            )

    return pd.concat(
        normalized,
        axis=1,
    )