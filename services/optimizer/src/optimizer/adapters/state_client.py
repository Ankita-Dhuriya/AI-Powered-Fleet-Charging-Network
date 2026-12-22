from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from typing import Any

import httpx


@dataclass(frozen=True, slots=True)
class VehicleState:
    vehicle_id: str
    state_of_charge_percent: float
    connected: bool
    charging_power_kw: float
    observed_at: datetime


class VehicleStateClient:
    """Adapter for obtaining the latest vehicle state."""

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

    def get_vehicle_state(
        self,
        *,
        tenant_id: str,
        vehicle_id: str,
    ) -> VehicleState:
        if not tenant_id.strip():
            raise ValueError("tenant_id must not be blank")

        if not vehicle_id.strip():
            raise ValueError("vehicle_id must not be blank")

        response = self._request(
            "GET",
            f"/api/v1/vehicles/{vehicle_id}/state",
            params={"tenantId": tenant_id},
        )

        payload: dict[str, Any] = response.json()

        soc = float(payload["stateOfChargePercent"])
        charging_power = float(payload.get("chargingPowerKw", 0.0))

        if not 0 <= soc <= 100:
            raise ValueError(
                "Vehicle state service returned invalid SOC"
            )

        if charging_power < 0:
            raise ValueError(
                "Vehicle state service returned negative charging power"
            )

        observed_at = datetime.fromisoformat(
            payload["observedAt"].replace("Z", "+00:00")
        )

        return VehicleState(
            vehicle_id=str(payload.get("vehicleId", vehicle_id)),
            state_of_charge_percent=soc,
            connected=bool(payload["connected"]),
            charging_power_kw=charging_power,
            observed_at=observed_at,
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
                f"Vehicle state service request failed: {exc}"
            ) from exc
        finally:
            if self._client is None:
                client.close()