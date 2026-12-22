from __future__ import annotations

from dataclasses import dataclass

import numpy as np
from sklearn.metrics import (
    mean_absolute_error,
    mean_squared_error,
)


@dataclass(frozen=True)
class RegressionMetrics:
    mae: float
    rmse: float

    def as_dict(self) -> dict[str, float]:
        return {
            "mae": self.mae,
            "rmse": self.rmse,
        }


def evaluate_regression(
    actual: np.ndarray,
    predicted: np.ndarray,
) -> RegressionMetrics:
    if actual.shape != predicted.shape:
        raise ValueError(
            "Actual and predicted arrays must have "
            "identical shapes.",
        )

    return RegressionMetrics(
        mae=float(
            mean_absolute_error(
                actual,
                predicted,
            )
        ),
        rmse=float(
            np.sqrt(
                mean_squared_error(
                    actual,
                    predicted,
                )
            )
        ),
    )