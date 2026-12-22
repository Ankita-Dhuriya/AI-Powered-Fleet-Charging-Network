from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from typing import Any

import httpx


@dataclass(frozen=True, slots=True)
class Forecast:
    forecast_type: str
    values: tuple[float, ...]
    generated_at: datetime
    model_version: str


class ForecastClient:
    """HTTP adapter for the forecasting service."""

    def __init__(
        self,
        *,
        base_url: str,
        timeout_seconds: float = 3.0,
        client: httpx.Client | None = None,
    ) -> None:
        if not base_url.strip():
            raise ValueError("base_url must not be blank")

        if timeout_seconds <= 0:
            raise ValueError("timeout_seconds must be positive")

        self._base_url = base_url.rstrip("/")
        self._timeout = timeout_seconds
        self._client = client

    def get_forecast(
        self,
        *,
        tenant_id: str,
        forecast_type: str,
        start: datetime,
        end: datetime,
    ) -> Forecast:
        if not tenant_id.strip():
            raise ValueError("tenant_id must not be blank")

        if not forecast_type.strip():
            raise ValueError("forecast_type must not be blank")

        if end <= start:
            raise ValueError("end must be after start")

        params = {
            "tenantId": tenant_id,
            "type": forecast_type,
            "start": start.isoformat(),
            "end": end.isoformat(),
        }

        response = self._request(
            "GET",
            "/api/v1/forecasts",
            params=params,
        )

        payload: dict[str, Any] = response.json()

        values = tuple(
            float(value)
            for value in payload.get("values", [])
        )

        if any(value < 0 for value in values):
            raise ValueError("Forecast values cannot be negative")

        generated_at = datetime.fromisoformat(
            payload["generatedAt"].replace("Z", "+00:00")
        )

        return Forecast(
            forecast_type=str(payload["forecastType"]),
            values=values,
            generated_at=generated_at,
            model_version=str(payload["modelVersion"]),
        )

    def _request(
        self,
        method: str,
        path: str,
        **kwargs: Any,
    ) -> httpx.Response:
        client = self._client or httpx.Client(
            timeout=self._timeout,
        )

        try:
            response = client.request(
                method,
                f"{self._base_url}{path}",
                **kwargs,
            )
            response.raise_for_status()
            return response
        except httpx.HTTPError as exc:
            raise RuntimeError(
                f"Forecast service request failed: {exc}"
            ) from exc
        finally:
            if self._client is None:
                client.close()