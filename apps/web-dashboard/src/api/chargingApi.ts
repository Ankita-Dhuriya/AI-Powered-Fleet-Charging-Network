import { apiClient } from "./apiClient";

export interface ChargingSession {
  id: string;
  tenantId: string;
  vehicleId: string;
  stationId: string;
  connectorId: string;
  status: string;
  requestedEnergyKwh: number;
  deliveredEnergyKwh: number;
  startedAt?: string;
  completedAt?: string;
}

export interface CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63 {
  vehicleId: string;
  stationId: string;
  connectorId: string;
  requestedEnergyKwh: number;
}

export const chargingApi = {
  listSessions(
    status?: string,
    signal?: AbortSignal,
  ): Promise<ChargingSession[]> {
    const query = status
      ? `?status=${encodeURIComponent(status)}`
      : "";

    return apiClient.get<ChargingSession[]>(
      `/charging-sessions${query}`,
      signal,
    );
  },

  getSession(
    id: string,
    signal?: AbortSignal,
  ): Promise<ChargingSession> {
    return apiClient.get<ChargingSession>(
      `/charging-sessions/${encodeURIComponent(id)}`,
      signal,
    );
  },

  createSession(
    request: CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63,
    signal?: AbortSignal,
  ): Promise<ChargingSession> {
    return apiClient.post<ChargingSession>(
      "/charging-sessions",
      request,
      signal,
    );
  },

  cancelSession(
    id: string,
    signal?: AbortSignal,
  ): Promise<void> {
    return apiClient.post<void>(
      `/charging-sessions/${encodeURIComponent(id)}/cancel`,
      {},
      signal,
    );
  },
};