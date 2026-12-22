from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from typing import Any

import httpx


@dataclass(frozen=True, slots=True)
class GridLimit:
    maximum_power_kw: float
    effective_from: datetime
    effective_to: datetime


class GridClient:
    """Adapter for retrieving current grid operating constraints."""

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

    def get_limit(
        self,
        *,
        tenant_id: str,
        depot_id: str,
        at: datetime,
    ) -> GridLimit:
        if not tenant_id.strip() or not depot_id.strip():
            raise ValueError("tenant_id and depot_id are required")

        response = self._request(
            "GET",
            "/api/v1/grid/constraints",
            params={
                "tenantId": tenant_id,
                "depotId": depot_id,
                "at": at.isoformat(),
            },
        )

        payload: dict[str, Any] = response.json()

        maximum = float(payload["maximumPowerKw"])

        if maximum <= 0:
            raise ValueError(
                "Grid service returned non-positive maximum power"
            )

        effective_from = datetime.fromisoformat(
            payload["effectiveFrom"].replace("Z", "+00:00")
        )

        effective_to = datetime.fromisoformat(
            payload["effectiveTo"].replace("Z", "+00:00")
        )

        if effective_to <= effective_from:
            raise ValueError(
                "Grid service returned an invalid validity interval"
            )

        return GridLimit(
            maximum_power_kw=maximum,
            effective_from=effective_from,
            effective_to=effective_to,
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
                f"Grid service request failed: {exc}"
            ) from exc
        finally:
            if self._client is None:
                client.close()