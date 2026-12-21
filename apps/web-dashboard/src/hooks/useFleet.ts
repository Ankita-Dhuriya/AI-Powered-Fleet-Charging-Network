import { useCallback, useEffect, useState } from "react";
import {
  fleetApi,
  type Fleet,
} from "../api/fleetApi";

interface UseFleetResult {
  fleets: Fleet[];
  loading: boolean;
  error: Error | null;
  refresh: () => Promise<void>;
}

export function useFleet(): UseFleetResult {
  const [fleets, setFleets] = useState<Fleet[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = useCallback(async (signal?: AbortSignal) => {
    setLoading(true);
    setError(null);

    try {
      const data = await fleetApi.list(signal);
      setFleets(data);
    } catch (cause) {
      if (cause instanceof DOMException && cause.name === "AbortError") {
        return;
      }

      setError(
        cause instanceof Error
          ? cause
          : new Error("Failed to load fleets."),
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
    fleets,
    loading,
    error,
    refresh,
  };
}