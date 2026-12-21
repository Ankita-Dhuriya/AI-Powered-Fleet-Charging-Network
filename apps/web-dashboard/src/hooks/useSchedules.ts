import { useCallback, useEffect, useState } from "react";
import {
  scheduleApi,
  type Schedule,
} from "../api/scheduleApi";

interface UseSchedulesResult {
  schedules: Schedule[];
  loading: boolean;
  error: Error | null;
  refresh: () => Promise<void>;
}

export function useSchedules(
  depotId?: string,
): UseSchedulesResult {
  const [schedules, setSchedules] = useState<Schedule[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      setLoading(true);
      setError(null);

      try {
        setSchedules(
          await scheduleApi.list(depotId, signal),
        );
      } catch (cause) {
        if (
          cause instanceof DOMException &&
          cause.name === "AbortError"
        ) {
          return;
        }

        setError(
          cause instanceof Error
            ? cause
            : new Error("Failed to load schedules."),
        );
      } finally {
        if (!signal?.aborted) {
          setLoading(false);
        }
      }
    },
    [depotId],
  );

  useEffect(() => {
    const controller = new AbortController();

    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  const refresh = useCallback(async () => {
    await load();
  }, [load]);

  return {
    schedules,
    loading,
    error,
    refresh,
  };
}