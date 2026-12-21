import { apiClient } from "./apiClient";

export interface Fleet {
  id: string;
  tenantId: string;
  name: string;
  status: string;
  vehicleCount: number;
}

export const fleetApi = {
  list(signal?: AbortSignal): Promise<Fleet[]> {
    return apiClient.get<Fleet[]>("/fleets", signal);
  },

  get(
    id: string,
    signal?: AbortSignal,
  ): Promise<Fleet> {
    return apiClient.get<Fleet>(
      `/fleets/${encodeURIComponent(id)}`,
      signal,
    );
  },
};