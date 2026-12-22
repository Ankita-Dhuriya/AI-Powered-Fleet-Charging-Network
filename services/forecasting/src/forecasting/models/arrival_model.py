from __future__ import annotations

from dataclasses import dataclass

import numpy as np
from sklearn.ensemble import RandomForestRegressor


@dataclass
class ArrivalModel:
    version: str = "1.0.0"

    def __post_init__(self) -> None:
        self.model = RandomForestRegressor(
            n_estimators=200,
            max_depth=12,
            min_samples_leaf=2,
            random_state=42,
            n_jobs=-1,
        )
        self._fitted = False

    def fit(
        self,
        features: np.ndarray,
        target_minutes: np.ndarray,
    ) -> "ArrivalModel":
        self.model.fit(features, target_minutes)
        self._fitted = True
        return self

    def predict(self, features: np.ndarray) -> np.ndarray:
        if not self._fitted:
            raise RuntimeError("Arrival model has not been fitted.")
        return np.maximum(
            self.model.predict(features),
            0.0,
        )