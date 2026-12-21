import { useCallback, useEffect, useState } from "react";
import {
  optimizationApi,
  type OptimizationRun,
} from "../api/optimizationApi";

interface UseOptimizationResult {
  runs: OptimizationRun[];
  loading: boolean;
  error: Error | null;
  refresh: () => Promise<void>;
}

export function useOptimization(): UseOptimizationResult {
  const [runs, setRuns] = useState<OptimizationRun[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = useCallback(async (signal?: AbortSignal) => {
    setLoading(true);
    setError(null);

    try {
      setRuns(await optimizationApi.listRuns(signal));
    } catch (cause) {
      if (cause instanceof DOMException && cause.name === "AbortError") {
        return;
      }

      setError(
        cause instanceof Error
          ? cause
          : new Error("Failed to load optimization runs."),
      );
    } finally {
      if (!signal?.aborted) {
        setLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    const controller = new AbortController();

    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  const refresh = useCallback(async () => {
    await load();
  }, [load]);

  return {
    runs,
    loading,
    error,
    refresh,
  };
}