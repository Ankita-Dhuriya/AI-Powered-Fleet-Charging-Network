// TODO: Generate the complete implementation for this source file.
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "/api/v1";

export interface Policy {
  id: string;
  name: string;
  description: string;
  enabled: boolean;
  version: number;
  configuration: Record<string, unknown>;
  updatedAt: string;
}

async function request<T>(
  path: string,
  options?: RequestInit,
): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    credentials: "include",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      ...options?.headers,
    },
  });

  if (!response.ok) {
    throw new Error(`Policy request failed: ${response.status}`);
  }

  return response.json();
}

export const policyApi = {
  list: () => request<Policy[]>("/admin/policies"),

  update: (
    id: string,
    payload: Pick<Policy, "enabled" | "configuration">,
  ) =>
    request<Policy>(`/admin/policies/${id}`, {
      method: "PATCH",
      body: JSON.stringify(payload),
    }),
};