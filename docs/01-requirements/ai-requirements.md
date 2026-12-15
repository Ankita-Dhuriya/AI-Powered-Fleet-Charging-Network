# Ai Requirements

# AI and Machine Learning Requirements

## AIR-001 — Explicit model purpose

Each deployed model MUST document its intended prediction target, input features, output schema, supported horizon, known limitations, and intended consumers.

## AIR-002 — Baseline comparison

Every predictive model MUST be evaluated against a documented simple baseline using a time-appropriate holdout dataset.

## AIR-003 — Reproducible training

Training MUST record dataset version, feature version, configuration, code revision, model artifact, and evaluation results.

## AIR-004 — No safety bypass

AI output MUST NOT bypass deterministic battery, station, connector, deadline, grid, authorization, or command validation.

## AIR-005 — Confidence and uncertainty

Where the model supports calibrated confidence or uncertainty estimates, these MUST be exposed to downstream consumers and used according to documented thresholds.

## AIR-006 — Invalid prediction handling

Consumers MUST validate model outputs. Missing, non-finite, out-of-range, stale, or schema-incompatible predictions MUST be rejected or handled through an approved fallback.

## AIR-007 — Monitoring

Production models SHOULD be monitored for prediction quality, feature drift, output distribution changes, latency, errors, and coverage.

## AIR-008 — Versioning and rollback

Models MUST have identifiable versions and a documented rollback procedure.

## AIR-009 — Evaluation metrics

- Demand forecasting: MAE and WAPE where meaningful.
- Arrival prediction: appropriate time-error metrics.
- Anomaly detection: precision, recall, and false-positive rate.
- Calibration: evaluate where probabilities drive decisions.

## AIR-010 — Human oversight

Recommendations that materially affect operational readiness MUST provide sufficient context for review and escalation.

## AIR-011 — Data protection

Training and inference data MUST respect tenant access boundaries, retention rules, and approved data-use policies.

## AIR-012 — Controlled deployment

New model versions SHOULD run in offline evaluation or shadow mode before influencing operational decisions.