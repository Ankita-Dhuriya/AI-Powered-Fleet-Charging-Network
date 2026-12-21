import { apiClient } from "./apiClient";

export interface OptimizationRun {
  id: string;
  tenantId: string;
  depotId: string;
  status: string;
  objective: string;
  startedAt?: string;
  completedAt?: string;
  objectiveValue?: number;
}

export interface CreateOptimizationRequest {
  depotId: string;
  horizonMinutes: number;
  objective: string;
}

export const optimizationApi = {
  listRuns(
    signal?: AbortSignal,
  ): Promise<OptimizationRun[]> {
    return apiClient.get<OptimizationRun[]>(
      "/optimization/runs",
      signal,
    );
  },

  getRun(
    id: string,
    signal?: AbortSignal,
  ): Promise<OptimizationRun> {
    return apiClient.get<OptimizationRun>(
      `/optimization/runs/${encodeURIComponent(id)}`,
      signal,
    );
  },

  createRun(
    request: CreateOptimizationRequest,
    signal?: AbortSignal,
  ): Promise<OptimizationRun> {
    return apiClient.post<OptimizationRun>(
      "/optimization/runs",
      request,
      signal,
    );
  },
};