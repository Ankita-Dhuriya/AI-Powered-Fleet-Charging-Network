import { useCallback, useEffect, useState } from "react";
import {
  vehicleApi,
  type Vehicle,
} from "../api/vehicleApi";

interface UseVehicleResult {
  vehicle: Vehicle | null;
  loading: boolean;
  error: Error | null;
  refresh: () => Promise<void>;
}

export function useVehicle(
  vehicleId: string | undefined,
): UseVehicleResult {
  const [vehicle, setVehicle] = useState<Vehicle | null>(null);
  const [loading, setLoading] = useState(Boolean(vehicleId));
  const [error, setError] = useState<Error | null>(null);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      if (!vehicleId) {
        setVehicle(null);
        setLoading(false);
        return;
      }

      setLoading(true);
      setError(null);

      try {
        setVehicle(
          await vehicleApi.get(vehicleId, signal),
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
            : new Error("Failed to load vehicle."),
        );
      } finally {
        if (!signal?.aborted) {
          setLoading(false);
        }
      }
    },
    [vehicleId],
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
    vehicle,
    loading,
    error,
    refresh,
  };
}