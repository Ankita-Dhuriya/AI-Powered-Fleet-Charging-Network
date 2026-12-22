from __future__ import annotations

import numpy as np

from forecasting.models.arrival_model import ArrivalModel


class ArrivalPredictor:

    def __init__(self, model: ArrivalModel) -> None:
        self.model = model

    def predict_minutes(
        self,
        features: np.ndarray,
    ) -> list[float]:
        predictions = self.model.predict(features)

        return [
            round(float(value), 2)
            for value in predictions
        ]