from __future__ import annotations

import numpy as np

from forecasting.models.demand_model import DemandModel


class DemandPredictor:

    def __init__(self, model: DemandModel) -> None:
        self.model = model

    def predict(
        self,
        features: np.ndarray,
    ) -> list[float]:
        predictions = self.model.predict(features)

        return [
            round(float(value), 4)
            for value in predictions
        ]