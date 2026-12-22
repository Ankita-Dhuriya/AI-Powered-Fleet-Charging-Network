from __future__ import annotations

from dataclasses import dataclass

import numpy as np
from sklearn.ensemble import HistGradientBoostingRegressor


@dataclass
class DemandModel:
    """Production-safe demand model wrapper."""

    version: str = "1.0.0"

    def __post_init__(self) -> None:
        self.model = HistGradientBoostingRegressor(
            max_iter=200,
            learning_rate=0.05,
            max_leaf_nodes=15,
            l2_regularization=1.0,
            random_state=42,
        )
        self._fitted = False

    def fit(
        self,
        features: np.ndarray,
        target_kw: np.ndarray,
    ) -> "DemandModel":
        self.model.fit(features, target_kw)
        self._fitted = True
        return self

    def predict(self, features: np.ndarray) -> np.ndarray:
        if not self._fitted:
            raise RuntimeError("Demand model has not been fitted.")
        return np.maximum(
            self.model.predict(features),
            0.0,
        )