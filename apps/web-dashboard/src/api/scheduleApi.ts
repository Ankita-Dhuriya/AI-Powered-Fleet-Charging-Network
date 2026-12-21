import { apiClient } from "./apiClient";

export interface Schedule {
  id: string;
  depotId: string;
  status: string;
  startTime: string;
  endTime: string;
  totalEnergyKwh: number;
  totalCost: number;
}

export const scheduleApi = {
  list(
    depotId?: string,
    signal?: AbortSignal,
  ): Promise<Schedule[]> {
    const query = depotId
      ? `?depotId=${encodeURIComponent(depotId)}`
      : "";

    return apiClient.get<Schedule[]>(
      `/schedules${query}`,
      signal,
    );
  },

  get(
    id: string,
    signal?: AbortSignal,
  ): Promise<Schedule> {
    return apiClient.get<Schedule>(
      `/schedules/${encodeURIComponent(id)}`,
      signal,
    );
  },
};