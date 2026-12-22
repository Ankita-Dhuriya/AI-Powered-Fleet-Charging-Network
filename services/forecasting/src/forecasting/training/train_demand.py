from __future__ import annotations

import argparse
from pathlib import Path

import joblib
import numpy as np

from forecasting.models.demand_model import DemandModel


def train(
    output: Path,
) -> None:
    rng = np.random.default_rng(42)

    features = rng.normal(
        0,
        1,
        size=(500, 8),
    )

    target = np.maximum(
        200 + features[:, 0] * 50 + rng.normal(0, 10, 500),
        0,
    )

    model = DemandModel().fit(
        features,
        target,
    )

    output.parent.mkdir(
        parents=True,
        exist_ok=True,
    )

    joblib.dump(model, output)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("models/demand.joblib"),
    )

    args = parser.parse_args()
    train(args.output)


if __name__ == "__main__":
    main()