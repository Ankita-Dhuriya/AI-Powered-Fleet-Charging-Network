import { useCallback, useEffect, useState } from "react";
import {
  stationApi,
  type Station,
} from "../api/stationApi";

interface UseStationsResult {
  stations: Station[];
  loading: boolean;
  error: Error | null;
  refresh: () => Promise<void>;
}

export function useStations(
  status?: string,
): UseStationsResult {
  const [stations, setStations] = useState<Station[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      setLoading(true);
      setError(null);

      try {
        setStations(
          await stationApi.list(status, signal),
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
            : new Error("Failed to load stations."),
        );
      } finally {
        if (!signal?.aborted) {
          setLoading(false);
        }
      }
    },
    [status],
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
    stations,
    loading,
    error,
    refresh,
  };
}