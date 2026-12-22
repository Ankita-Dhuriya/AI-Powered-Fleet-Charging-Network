from __future__ import annotations

from dataclasses import dataclass

import numpy as np
from sklearn.ensemble import IsolationForest


@dataclass
class AnomalyModel:
    version: str = "1.0.0"

    def __post_init__(self) -> None:
        self.model = IsolationForest(
            n_estimators=200,
            contamination="auto",
            random_state=42,
            n_jobs=-1,
        )
        self._fitted = False

    def fit(
        self,
        features: np.ndarray,
    ) -> "AnomalyModel":
        self.model.fit(features)
        self._fitted = True
        return self

    def predict(
        self,
        features: np.ndarray,
    ) -> tuple[np.ndarray, np.ndarray]:
        if not self._fitted:
            raise RuntimeError("Anomaly model has not been fitted.")

        labels = self.model.predict(features)
        scores = -self.model.score_samples(features)

        return labels, scores