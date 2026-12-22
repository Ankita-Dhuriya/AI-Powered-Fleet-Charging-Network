from __future__ import annotations

import numpy as np
import pandas as pd


def build_fleet_features(
    vehicle_count: list[int],
    demand_kw: list[float],
) -> pd.DataFrame:
    """Create fleet-utilization features with safe handling of empty data."""
    count = np.asarray(vehicle_count, dtype=float)
    demand = np.asarray(demand_kw, dtype=float)

    size = max(len(count), len(demand))

    if size == 0:
        return pd.DataFrame(
            columns=[
                "vehicle_count",
                "demand_kw",
                "demand_per_vehicle",
            ]
        )

    count = np.resize(count, size)
    demand = np.resize(demand, size)

    safe_count = np.maximum(count, 1)

    return pd.DataFrame(
        {
            "vehicle_count": count,
            "demand_kw": demand,
            "demand_per_vehicle": demand / safe_count,
        }
    )