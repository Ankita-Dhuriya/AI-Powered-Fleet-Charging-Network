from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from decimal import Decimal
from typing import Any

import httpx


@dataclass(frozen=True, slots=True)
class PricePoint:
    effective_from: datetime
    effective_to: datetime
    price_per_kwh: Decimal
    currency: str


class PriceClient:
    """Adapter for retrieving time-of-use electricity prices."""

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

    def get_prices(
        self,
        *,
        tenant_id: str,
        depot_id: str,
        start: datetime,
        end: datetime,
    ) -> list[PricePoint]:
        if not tenant_id.strip() or not depot_id.strip():
            raise ValueError("tenant_id and depot_id are required")

        if end <= start:
            raise ValueError("end must be after start")

        response = self._request(
            "GET",
            "/api/v1/energy/prices",
            params={
                "tenantId": tenant_id,
                "depotId": depot_id,
                "start": start.isoformat(),
                "end": end.isoformat(),
            },
        )

        payload: dict[str, Any] = response.json()

        result: list[PricePoint] = []

        for item in payload.get("prices", []):
            price = Decimal(str(item["pricePerKwh"]))

            if price < 0:
                raise ValueError(
                    "Electricity price cannot be negative"
                )

            effective_from = datetime.fromisoformat(
                item["effectiveFrom"].replace("Z", "+00:00")
            )

            effective_to = datetime.fromisoformat(
                item["effectiveTo"].replace("Z", "+00:00")
            )

            if effective_to <= effective_from:
                raise ValueError(
                    "Invalid electricity price interval"
                )

            result.append(
                PricePoint(
                    effective_from=effective_from,
                    effective_to=effective_to,
                    price_per_kwh=price,
                    currency=str(item.get("currency", "INR")),
                )
            )

        return result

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
                f"Price service request failed: {exc}"
            ) from exc
        finally:
            if self._client is None:
                client.close()