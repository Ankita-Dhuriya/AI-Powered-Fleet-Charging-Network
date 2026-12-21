export type OptimizationStatus =
  | "queued"
  | "running"
  | "completed"
  | "failed"
  | "cancelled";

export type OptimizationObjective =
  | "cost"
  | "energy"
  | "deadline"
  | "balanced";

export interface OptimizationRun {
  id: string;
  tenantId: string;
  depotId: string;
  status: OptimizationStatus | string;
  objective: OptimizationObjective | string;
  startedAt?: string;
  completedAt?: string;
  objectiveValue?: number;
  solverName?: string;
  solverVersion?: string;
}

export interface OptimizationConstraint {
  id: string;
  type: string;
  name: string;
  enabled: boolean;
  limit?: number;
}