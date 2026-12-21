import { apiClient } from "./apiClient";

export interface Vehicle {
  id: string;
  fleetId: string;
  status: string;
  batteryCapacityKwh: number;
  socPercent: number;
  maxChargePowerKw: number;
  latitude?: number;
  longitude?: number;
}

export const vehicleApi = {
  list(
    fleetId?: string,
    signal?: AbortSignal,
  ): Promise<Vehicle[]> {
    const query = fleetId
      ? `?fleetId=${encodeURIComponent(fleetId)}`
      : "";

    return apiClient.get<Vehicle[]>(
      `/vehicles${query}`,
      signal,
    );
  },

  get(
    id: string,
    signal?: AbortSignal,
  ): Promise<Vehicle> {
    return apiClient.get<Vehicle>(
      `/vehicles/${encodeURIComponent(id)}`,
      signal,
    );
  },
};