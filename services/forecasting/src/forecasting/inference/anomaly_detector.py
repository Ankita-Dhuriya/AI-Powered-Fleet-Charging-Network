from __future__ import annotations

import numpy as np

from forecasting.models.anomaly_model import AnomalyModel


class AnomalyDetector:

    def __init__(
        self,
        model: AnomalyModel,
    ) -> None:
        self.model = model

    def detect(
        self,
        features: np.ndarray,
    ) -> tuple[list[bool], list[float]]:
        labels, scores = self.model.predict(features)

        anomalies = [
            int(label) == -1
            for label in labels
        ]

        return (
            anomalies,
            [round(float(score), 6) for score in scores],
        )

    @staticmethod
    def severity(score: float) -> str:
        if score >= 0.75:
            return "HIGH"
        if score >= 0.45:
            return "MEDIUM"
        return "LOW"