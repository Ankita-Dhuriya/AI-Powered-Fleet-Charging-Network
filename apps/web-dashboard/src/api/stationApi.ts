import { apiClient } from "./apiClient";

export interface Connector {
  id: string;
  connectorType: string;
  maxPowerKw: number;
  status: string;
}

export interface Station {
  id: string;
  depotId: string;
  name: string;
  status: string;
  connectorCount: number;
  connectors?: Connector[];
}

export const stationApi = {
  list(
    status?: string,
    signal?: AbortSignal,
  ): Promise<Station[]> {
    const query = status
      ? `?status=${encodeURIComponent(status)}`
      : "";

    return apiClient.get<Station[]>(
      `/stations${query}`,
      signal,
    );
  },

  get(
    id: string,
    signal?: AbortSignal,
  ): Promise<Station> {
    return apiClient.get<Station>(
      `/stations/${encodeURIComponent(id)}`,
      signal,
    );
  },
};